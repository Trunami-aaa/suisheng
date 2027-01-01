package com.max.suisheng;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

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
        String best = null; double bw = 0;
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
}