package com.max.suisheng;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Kg {
    private static final String UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36";
    public static String resolve(Track t) {
        try {
            String q = URLEncoder.encode(t.title + " " + t.artist, "UTF-8");
            String s = get("https://songsearch.kugou.com/song_search_v2?keyword=" + q + "&page=1&pagesize=3");
            JSONObject j = new JSONObject(s);
            JSONObject d = j.optJSONObject("data");
            if (d == null) return null;
            JSONArray lists = d.optJSONArray("lists");
            if (lists == null) return null;
            int n = Math.min(lists.length(), 3);
            for (int i = 0; i < n; i++) {
                JSONObject it = lists.optJSONObject(i);
                if (it == null) continue;
                String hash = it.optString("FileHash");
                if (hash.length() == 0) hash = it.optString("HQFileHash");
                if (hash.length() == 0) continue;
                String r = get("https://mcp.nianxinxz.com/share/ceshi/kg.php?id=" + hash);
                JSONObject jo = new JSONObject(r);
                String u = jo.optString("url");
                if (u != null && u.startsWith("http")) return u;
            }
        } catch (Exception e) { }
        return null;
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