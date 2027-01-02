package com.max.suisheng;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Store {
    private final SharedPreferences sp;

    public Store(Context c) {
        sp = c.getSharedPreferences("suisheng", Context.MODE_PRIVATE);
    }

    private JSONObject aw() {
        try { return new JSONObject(sp.getString("aw", "{}")); }
        catch (Exception e) { return new JSONObject(); }
    }

    private void putAw(JSONObject o) {
        sp.edit().putString("aw", o.toString()).apply();
    }

    public double affinity(Track t) {
        double w = aw().optDouble(t.artist, 0);
        return Math.min(1.0, w / 6.0);
    }

    private void bump(String artist, double d) {
        if (artist == null || artist.length() == 0) return;
        JSONObject o = aw();
        double w = o.optDouble(artist, 0) + d;
        if (w < 0) w = 0;
        try { o.put(artist, w); } catch (Exception e) { }
        putAw(o);
    }

    public void like(Track t) {
        bump(t.artist, 3.0);
        markSeen(t.key());
    }

    public void dislike(Track t) {
        bump(t.artist, -2.0);
        markSeen(t.key());
    }

    public void complete(Track t) {
        bump(t.artist, 0.6);
        markSeen(t.key());
    }

    private void markSeen(String k) {
        sp.edit().putBoolean("s" + k.hashCode(), true).apply();
    }

    public boolean seenBefore(String k) {
        return sp.getBoolean("s" + k.hashCode(), false);
    }

    private JSONArray rec() {
        try { return new JSONArray(sp.getString("recent", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    public boolean recentContains(String k) {
        JSONArray a = rec();
        for (int i = 0; i < a.length(); i++) {
            if (k.equals(a.optString(i))) return true;
        }
        return false;
    }

    public void addRecent(String k) {
        JSONArray a = rec();
        JSONArray b = new JSONArray();
        b.put(k);
        for (int i = 0; i < a.length() && b.length() < 30; i++) b.put(a.optString(i));
        sp.edit().putString("recent", b.toString()).apply();
    }

    public void countPlay() {
        sp.edit().putInt("plays", sp.getInt("plays", 0) + 1).apply();
    }

    public int plays() { return sp.getInt("plays", 0); }

    public String topArtists() {
        JSONObject o = aw();
        if (o.length() == 0) return "还没口味";
        String best = null;
        double bw = 0;
        JSONArray names = o.names();
        if (names == null) return "还没口味";
        for (int i = 0; i < names.length(); i++) {
            String n = names.optString(i);
            double w = o.optDouble(n, 0);
            if (w > bw) { bw = w; best = n; }
        }
        if (best == null) return "还没口味";
        return best;
    }

    // ---------- 喜欢的歌 ----------
    private JSONArray likedArr() {
        try { return new JSONArray(sp.getString("liked", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }

    public List<Track> likedList() {
        List<Track> out = new ArrayList<Track>();
        JSONArray a = likedArr();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            try { out.add(Track.fromJson(o)); } catch (Exception e) { }
        }
        return out;
    }

    public boolean isLiked(Track t) {
        String k = t.key();
        JSONArray a = likedArr();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            if (k.equals(o.optString("artist") + "|" + o.optString("title"))) return true;
        }
        return false;
    }

    public void addLiked(Track t) {
        if (isLiked(t)) return;
        JSONArray a = likedArr();
        a.put(t.toJson());
        sp.edit().putString("liked", a.toString()).apply();
    }

    public void removeLiked(Track t) {
        String k = t.key();
        JSONArray a = likedArr();
        JSONArray b = new JSONArray();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            if (k.equals(o.optString("artist") + "|" + o.optString("title"))) continue;
            b.put(o);
        }
        sp.edit().putString("liked", b.toString()).apply();
    }

    public boolean toggleLiked(Track t) {
        if (isLiked(t)) { removeLiked(t); return false; }
        addLiked(t);
        return true;
    }

    // ---------- 听歌时长 ----------
    public long listenMs() { return sp.getLong("listenMs", 0L); }

    public void addListenMs(long ms) {
        sp.edit().putLong("listenMs", sp.getLong("listenMs", 0L) + ms).apply();
    }

    // ---------- 悬浮词外观 ----------
    public int ovFg() { return sp.getInt("ov_fg", 0xFFFFFFFF); }

    public void setOvFg(int c) { sp.edit().putInt("ov_fg", c).apply(); }

    public int ovBg() { return sp.getInt("ov_bg", 0xFF1E293B); }

    public void setOvBg(int c) { sp.edit().putInt("ov_bg", c).apply(); }

    public int ovAlpha() { return sp.getInt("ov_alpha", 204); }

    public void setOvAlpha(int a) { sp.edit().putInt("ov_alpha", a).apply(); }

    // ---------- 音源开关 ----------
    public boolean srcOn(String name) { return sp.getBoolean(Source.keyOf(name), true); }

    public void setSrcOn(String name, boolean on) {
        sp.edit().putBoolean(Source.keyOf(name), on).apply();
    }

    public Set<String> enabledSources() {
        Set<String> s = new HashSet<String>();
        for (int i = 0; i < Source.ALL.length; i++) {
            if (srcOn(Source.ALL[i])) s.add(Source.ALL[i]);
        }
        return s;
    }
}