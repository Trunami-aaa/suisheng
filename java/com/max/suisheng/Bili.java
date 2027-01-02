package com.max.suisheng;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Bili {
    private static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36";
    private static String cookie = null;

    private static synchronized String cookie() {
        if (cookie != null) return cookie;
        try {
            String s = raw("https://api.bilibili.com/x/frontend/finger/spi", null);
            JSONObject o = new JSONObject(s);
            JSONObject d = o.optJSONObject("data");
            if (d != null) {
                cookie = "buvid3=" + d.optString("b_3") + "; buvid4=" + d.optString("b_4");
            } else {
                cookie = "";
            }
        } catch (Exception e) {
            cookie = "";
        }
        return cookie;
    }

    private static String raw(String url, String ref) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Referer", ref == null ? "https://www.bilibili.com/" : ref);
        if (cookie != null && cookie.length() > 0) c.setRequestProperty("Cookie", cookie);
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
        in.close();
        c.disconnect();
        return new String(bo.toByteArray(), "UTF-8");
    }

    private static void findBvid(Track t) {
        try {
            cookie();
            String q = URLEncoder.encode(t.title + " " + t.artist, "UTF-8");
            String s = raw("https://api.bilibili.com/x/web-interface/search/type?search_type=video&keyword=" + q, null);
            JSONObject o = new JSONObject(s);
            JSONObject d = o.optJSONObject("data");
            if (d == null) return;
            JSONArray arr = d.optJSONArray("result");
            if (arr == null) return;
            int n = Math.min(arr.length(), 6);
            for (int i = 0; i < n; i++) {
                JSONObject v = arr.optJSONObject(i);
                if (v == null) continue;
                String bv = v.optString("bvid");
                if (bv == null || bv.length() == 0) continue;
                t.bvid = bv;
                return;
            }
        } catch (Exception e) { }
    }

    public static Stream resolve(Track t) {
        try {
            cookie();
            if (t.bvid == null || t.bvid.length() == 0) findBvid(t);
            if (t.bvid == null || t.bvid.length() == 0) return null;
            if (t.cid == null || t.cid.length() == 0) {
                JSONObject v = new JSONObject(raw("https://api.bilibili.com/x/web-interface/view?bvid=" + t.bvid, null));
                JSONObject d = v.optJSONObject("data");
                if (d == null) return null;
                t.cid = d.optString("cid");
            }
            if (t.cid == null || t.cid.length() == 0) return null;
            String pu = raw("https://api.bilibili.com/x/player/playurl?bvid=" + t.bvid + "&cid=" + t.cid + "&fnval=16&fourk=1", null);
            JSONObject pj = new JSONObject(pu);
            JSONObject pd = pj.optJSONObject("data");
            if (pd == null) return null;
            JSONObject dash = pd.optJSONObject("dash");
            if (dash != null) {
                JSONArray aud = dash.optJSONArray("audio");
                if (aud != null && aud.length() > 0) {
                    String best = null;
                    long bw = -1;
                    for (int i = 0; i < aud.length(); i++) {
                        JSONObject a = aud.optJSONObject(i);
                        if (a == null) continue;
                        long b = a.optLong("bandwidth", 0);
                        if (b > bw) {
                            bw = b;
                            best = a.optString("baseUrl");
                            if (best == null || best.length() == 0) best = a.optString("base_url");
                        }
                    }
                    if (best != null && best.length() > 0) {
                        return new Stream(best, Source.BILI)
                                .h("Referer", "https://www.bilibili.com/")
                                .h("User-Agent", UA);
                    }
                }
            }
        } catch (Exception e) { }
        return null;
    }
}