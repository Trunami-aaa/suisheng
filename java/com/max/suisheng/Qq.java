package com.max.suisheng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Qq {
    private static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36";

    public static String resolve(Track t) {
        try {
            String key = URLEncoder.encode(t.title + " " + t.artist, "UTF-8");
            String s = get("https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg?key=" + key + "&format=json&g_tk=5381");
            JSONObject o = new JSONObject(s);
            JSONObject data = o.optJSONObject("data");
            if (data == null) return null;
            JSONObject song = data.optJSONObject("song");
            if (song == null) return null;
            JSONArray list = song.optJSONArray("itemlist");
            if (list == null || list.length() == 0) return null;
            JSONObject it = list.optJSONObject(0);
            if (it == null) return null;
            String mid = it.optString("mid");
            if (mid.length() == 0) return null;

            String rr = get("https://mcp.nianxinxz.com/share/ceshi/tx.php?id=" + mid);
            JSONObject jo = new JSONObject(rr);
            String uu = jo.optString("url");
            if (uu != null && uu.startsWith("http")) return uu;
        } catch (Exception e) { }
        return null;
    }

    static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Referer", "https://y.qq.com/");
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bo.write(buf, 0, r);
        in.close();
        c.disconnect();
        return new String(bo.toByteArray(), "UTF-8");
    }

    static String post(String url, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Referer", "https://y.qq.com/");
        c.setRequestProperty("Content-Type", "application/json");
        OutputStream os = c.getOutputStream();
        os.write(body.getBytes("UTF-8"));
        os.close();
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