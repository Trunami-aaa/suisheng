package com.max.suisheng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class Kuwo {
    private static final String UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36";
    private static final String SEARCH_TAIL = "&ver=kwplayer_ar_9.2.2.1&vipver=1&show_copyright_off=1&newver=1"
            + "&cluster=0&strategy=2012&encoding=utf8&rformat=json&mobi=1";

    public static List<Track> searchSongs(String q) {
        List<Track> out = new ArrayList<Track>();
        try {
            String s = get("http://search.kuwo.cn/r.s?client=kt&pn=0&rn=15&ft=music&all="
                    + URLEncoder.encode(q, "UTF-8") + SEARCH_TAIL);
            JSONObject o = new JSONObject(s);
            JSONArray arr = o.optJSONArray("abslist");
            if (arr == null) return out;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it == null) continue;
                Track t = parse(it, "搜索", i + 1, arr.length());
                if (t != null) out.add(t);
            }
        } catch (Exception e) { }
        return out;
    }

    public static List<String> searchArtists(String q) {
        List<String> out = new ArrayList<String>();
        try {
            String s = get("http://search.kuwo.cn/r.s?client=kt&pn=0&rn=5&ft=artist&all="
                    + URLEncoder.encode(q, "UTF-8") + SEARCH_TAIL);
            JSONObject o = new JSONObject(s);
            JSONArray arr = o.optJSONArray("abslist");
            if (arr == null) return out;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it == null) continue;
                String n = it.optString("ARTIST");
                if (n.length() > 0) out.add(n);
            }
        } catch (Exception e) { }
        return out;
    }

    private static Track parse(JSONObject it, String source, int i, int total) {
        String name = it.optString("SONGNAME");
        if (name == null || name.length() == 0) return null;
        String artist = it.optString("ARTIST");
        if (artist.length() == 0) artist = "未知";
        Track t = new Track(name, artist, source, i, total);
        String rid = it.optString("MUSICRID");
        if (rid.startsWith("MUSIC_")) rid = rid.substring(6);
        t.rid = rid;
        String c = it.optString("web_albumpic_short");
        if (c != null && c.length() > 0) t.cover = "https://img1.kuwo.cn/star/albumcover/" + c;
        t.durationSec = (int) it.optDouble("DURATION", 0);
        if (t.durationSec > 0 && t.durationSec < 30) return null;
        return t;
    }

    public static String resolve(Track t) {
        if (t.rid != null && t.rid.length() > 0) {
            String u = urlFor(t.rid);
            if (u != null) return u;
        }
        try {
            String q = URLEncoder.encode(t.title + " " + t.artist, "UTF-8");
            String s = get("http://search.kuwo.cn/r.s?client=kt&pn=0&rn=5&ft=music&all=" + q + SEARCH_TAIL);
            JSONArray arr = new JSONObject(s).optJSONArray("abslist");
            if (arr == null) return null;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it == null) continue;
                double dd = it.optDouble("DURATION", 0);
                if (dd > 0 && dd < 30) continue;
                String rid = it.optString("MUSICRID");
                if (rid.startsWith("MUSIC_")) rid = rid.substring(6);
                String u = urlFor(rid);
                if (u != null) {
                    t.rid = rid;
                    if (t.cover == null) {
                        String c = it.optString("web_albumpic_short");
                        if (c != null && c.length() > 0) t.cover = "https://img1.kuwo.cn/star/albumcover/" + c;
                    }
                    return u;
                }
            }
        } catch (Exception e) { }
        return null;
    }

    private static String urlFor(String rid) {
        String[] brs = { "128kmp3", "192kmp3" };
        for (String br : brs) {
            try {
                String r = get("https://antiserver.kuwo.cn/anti.s?type=convert_url3&format=mp3&response=url&rid=" + rid + "&br=" + br);
                JSONObject jo = new JSONObject(r);
                String u = jo.optString("url");
                if (u != null && u.startsWith("http")) return u;
            } catch (Exception e) { }
        }
        try {
            String r = get("http://antiserver.kuwo.cn/anti.s?type=convert_url&format=mp3&response=url&rid=MUSIC_" + rid);
            r = r.trim();
            if (r.startsWith("http")) return r;
        } catch (Exception e) { }
        try {
            String r = get("https://mcp.nianxinxz.com/share/ceshi/kw.php?id=" + rid);
            JSONObject jo = new JSONObject(r);
            JSONObject d = jo.optJSONObject("data");
            String u = d == null ? null : d.optString("url");
            if (u != null && u.startsWith("http")) return u;
        } catch (Exception e) { }
        return null;
    }

    public static Lrc fetchLyrics(String rid) {
        try {
            String s = get("https://m.kuwo.cn/newh5/singles/songinfoandlrc?musicId=" + rid + "&httpsStatus=1");
            JSONObject o = new JSONObject(s);
            JSONObject d = o.optJSONObject("data");
            if (d == null) return null;
            JSONArray arr = d.optJSONArray("lrclist");
            if (arr == null || arr.length() == 0) return null;
            int n = arr.length();
            Lrc L = new Lrc();
            L.times = new long[n];
            L.lines = new String[n];
            for (int i = 0; i < n; i++) {
                JSONObject it = arr.optJSONObject(i);
                if (it == null) { L.times[i] = 0; L.lines[i] = ""; continue; }
                L.times[i] = (long) (it.optDouble("time", 0) * 1000);
                L.lines[i] = it.optString("lineLyric");
            }
            return L;
        } catch (Exception e) {
            return null;
        }
    }

    static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", UA);
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
        in.close();
        c.disconnect();
        return new String(bo.toByteArray(), "UTF-8");
    }
}