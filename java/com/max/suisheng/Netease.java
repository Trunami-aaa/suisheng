package com.max.suisheng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Netease {
    private static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36";

    public static String resolve(Track t) {
        if (t.nid != null && t.nid.length() > 0) {
            String real = probe("https://music.163.com/song/media/outer/url?id=" + t.nid + ".mp3");
            if (real != null) return real;
            String en = enhance(t.nid);
            if (en != null) return en;
        }
        try {
            String q = URLEncoder.encode(t.title + " " + t.artist, "UTF-8");
            String s = get("https://music.163.com/api/search/get?s=" + q + "&type=1&limit=5");
            JSONObject o = new JSONObject(s);
            JSONObject r = o.optJSONObject("result");
            if (r == null) return null;
            JSONArray songs = r.optJSONArray("songs");
            if (songs == null) return null;
            int n = Math.min(songs.length(), 5);
            for (int i = 0; i < n; i++) {
                JSONObject song = songs.optJSONObject(i);
                if (song == null) continue;
                String id = song.optString("id");
                if (id.length() == 0) continue;
                String real = probe("https://music.163.com/song/media/outer/url?id=" + id + ".mp3");
                if (real != null) return real;
                String en = enhance(id);
                if (en != null) return en;
            }
        } catch (Exception e) { }
        return null;
    }

    static String enhance(String id) {
        try {
            String s = get("https://music.163.com/api/song/enhance/player/url/v1?ids=[" + id + "]&level=standard&encodeType=mp3");
            JSONObject o = new JSONObject(s);
            JSONArray d = o.optJSONArray("data");
            if (d == null || d.length() == 0) return null;
            JSONObject it = d.optJSONObject(0);
            if (it == null) return null;
            String u = it.optString("url");
            if (u != null && u.startsWith("http")) return u;
        } catch (Exception e) { }
        return null;
    }
    private static String probe(String u) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setRequestProperty("User-Agent", UA);
            int code = c.getResponseCode();
            String ct = c.getContentType();
            String fin = c.getURL().toString();
            c.disconnect();
            if (code == 200 && ct != null
                    && (ct.contains("audio") || ct.contains("mpeg") || ct.contains("octet"))) {
                return fin;
            }
        } catch (Exception e) { }
        return null;
    }

    static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Referer", "https://music.163.com/");
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
        in.close();
        c.disconnect();
        return new String(bo.toByteArray(), "UTF-8");
    }

    public static java.util.List<Track> searchSongs(String q) {
        java.util.List<Track> out = new java.util.ArrayList<Track>();
        try {
            String s = get("https://music.163.com/api/search/get?s=" + URLEncoder.encode(q, "UTF-8") + "&type=1&limit=20");
            JSONObject o = new JSONObject(s);
            JSONObject r = o.optJSONObject("result");
            if (r == null) return out;
            JSONArray songs = r.optJSONArray("songs");
            if (songs == null) return out;
            for (int i = 0; i < songs.length(); i++) {
                JSONObject it = songs.optJSONObject(i);
                if (it == null) continue;
                String name = it.optString("name");
                if (name.length() == 0) continue;
                String artist = "未知";
                JSONArray ar = it.optJSONArray("artists");
                if (ar != null && ar.length() > 0) {
                    JSONObject a0 = ar.optJSONObject(0);
                    if (a0 != null && a0.optString("name").length() > 0) artist = a0.optString("name");
                }
                long dur = it.optLong("duration", 0);
                if (dur > 0 && dur < 30000) continue;
                Track t = new Track(name, artist, "搜索", i + 1, songs.length());
                t.nid = it.optString("id");
                t.vip = it.optInt("fee", 0) > 0;
                JSONObject al = it.optJSONObject("album");
                if (al != null) { String pic = al.optString("picUrl"); if (pic.length() > 0) t.cover = pic; }
                t.durationSec = (int) (dur / 1000);
                out.add(t);
            }
        } catch (Exception e) { }
        return out;
    }
    public static java.util.List<String> searchArtists(String q) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        try {
            String s = get("https://music.163.com/api/search/get?s=" + URLEncoder.encode(q, "UTF-8") + "&type=100&limit=5");
            JSONObject o = new JSONObject(s);
            JSONObject r = o.optJSONObject("result");
            if (r == null) return out;
            JSONArray ar = r.optJSONArray("artists");
            if (ar == null) return out;
            for (int i = 0; i < ar.length(); i++) {
                JSONObject it = ar.optJSONObject(i);
                if (it == null) continue;
                String n = it.optString("name");
                if (n.length() > 0) out.add(n);
            }
        } catch (Exception e) { }
        return out;
    }
    public static Lrc fetchLyrics(String nid) {
        try {
            String s = get("https://interface3.music.163.com/api/song/lyric?id=" + nid + "&lv=1&kv=1&tv=-1");
            JSONObject o = new JSONObject(s);
            JSONObject l = o.optJSONObject("lrc");
            if (l == null) return null;
            String txt = l.optString("lyric");
            if (txt.length() == 0) return null;
            java.util.List<Long> ts = new java.util.ArrayList<Long>();
            java.util.List<String> ls = new java.util.ArrayList<String>();
            String[] arr = txt.split("\n");
            for (int i = 0; i < arr.length; i++) {
                String line = arr[i].trim();
                if (line.length() == 0) continue;
                int p = 0;
                java.util.List<Long> stamps = new java.util.ArrayList<Long>();
                while (p < line.length() && line.charAt(p) == '[') {
                    int q2 = line.indexOf(']', p);
                    if (q2 < 0) break;
                    String tag = line.substring(p + 1, q2);
                    int colon = tag.indexOf(':');
                    if (colon > 0) {
                        try {
                            long mm = Long.parseLong(tag.substring(0, colon));
                            String ss = tag.substring(colon + 1);
                            int dot = ss.indexOf('.');
                            if (dot < 0) dot = ss.indexOf(':');
                            double sec;
                            if (dot >= 0) sec = Double.parseDouble(ss.substring(0, dot)) + Double.parseDouble("0" + ss.substring(dot)) * (ss.charAt(dot) == ':' ? 1000.0 : 1.0);
                            else sec = Double.parseDouble(ss);
                            stamps.add(mm * 60000L + (long) (sec * 1000));
                        } catch (Exception ee) { }
                    }
                    p = q2 + 1;
                }
                String text = line.substring(p).trim();
                for (int k = 0; k < stamps.size(); k++) { ts.add(stamps.get(k)); ls.add(text); }
            }
            int n = ts.size();
            if (n == 0) return null;
            Lrc L = new Lrc();
            L.times = new long[n];
            L.lines = new String[n];
            for (int i = 0; i < n; i++) { L.times[i] = ts.get(i); L.lines[i] = ls.get(i); }
            for (int i = 1; i < n; i++) {
                long tv = L.times[i]; String sv = L.lines[i];
                int j2 = i - 1;
                while (j2 >= 0 && L.times[j2] > tv) { L.times[j2 + 1] = L.times[j2]; L.lines[j2 + 1] = L.lines[j2]; j2--; }
                L.times[j2 + 1] = tv; L.lines[j2 + 1] = sv;
            }
            return L;
        } catch (Exception e) { return null; }
    }
    public static void fetchCharts(java.util.List<Track> pool) {
        String[] names = { "热歌榜", "飙升榜", "新歌榜" };
        int[] ids = { 3778678, 19723756, 3779629 };
        for (int i = 0; i < ids.length; i++) {
            try {
                JSONObject o = new JSONObject(get("https://music.163.com/api/playlist/detail?id=" + ids[i]));
                JSONObject r = o.optJSONObject("result");
                if (r == null) continue;
                JSONArray tr = r.optJSONArray("tracks");
                if (tr == null) continue;
                int n = Math.min(tr.length(), 60);
                for (int j = 0; j < n; j++) {
                    JSONObject t = tr.optJSONObject(j);
                    if (t == null) continue;
                    String name = t.optString("name");
                    if (name == null || name.length() == 0) continue;
                    String artist = "未知";
                    JSONArray ar = t.optJSONArray("artists");
                    if (ar != null && ar.length() > 0) {
                        JSONObject a0 = ar.optJSONObject(0);
                        if (a0 != null && a0.optString("name").length() > 0) artist = a0.optString("name");
                    }
                    Track trk = new Track(name, artist, names[i], j + 1, n);
                    trk.nid = t.optString("id");
                    trk.vip = t.optInt("fee", 0) > 0;
                    JSONObject al = t.optJSONObject("album");
                    if (al != null) { String pic = al.optString("picUrl"); if (pic.length() > 0) trk.cover = pic; }
                    pool.add(trk);
                }
            } catch (Exception e) { }
        }
    }
}