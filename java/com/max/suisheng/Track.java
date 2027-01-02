package com.max.suisheng;

import org.json.JSONObject;

public class Track {
    public final String title;
    public final String artist;
    public final String source;
    public final int rank;
    public final int total;
    public String rid;
    public String nid;
    public String mid;
    public String hash;
    public String bvid;
    public String cid;
    public String cover;
    public String usedSrc;
    public int durationSec;
    public boolean vip;

    public Track(String title, String artist, String source, int rank, int total) {
        this.title = title;
        this.artist = artist;
        this.source = source;
        this.rank = rank;
        this.total = total;
    }

    public String key() {
        return artist + "|" + title;
    }

    public String srcTag() {
        if (usedSrc != null && usedSrc.length() > 0) return usedSrc;
        return "待定";
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("title", title);
            o.put("artist", artist);
            o.put("source", source);
            o.put("rank", rank);
            o.put("total", total);
            if (nid != null) o.put("nid", nid);
            if (mid != null) o.put("mid", mid);
            if (bvid != null) o.put("bvid", bvid);
            if (cid != null) o.put("cid", cid);
            if (cover != null) o.put("cover", cover);
            if (usedSrc != null) o.put("usedSrc", usedSrc);
            o.put("vip", vip);
            o.put("dur", durationSec);
        } catch (Exception e) { }
        return o;
    }

    public static Track fromJson(JSONObject o) {
        Track t = new Track(o.optString("title", ""), o.optString("artist", ""),
                o.optString("source", "喜欢"), o.optInt("rank", 1), o.optInt("total", 1));
        if (o.has("nid")) t.nid = o.optString("nid");
        if (o.has("mid")) t.mid = o.optString("mid");
        if (o.has("bvid")) t.bvid = o.optString("bvid");
        if (o.has("cid")) t.cid = o.optString("cid");
        if (o.has("cover")) t.cover = o.optString("cover");
        if (o.has("usedSrc")) t.usedSrc = o.optString("usedSrc");
        t.vip = o.optBoolean("vip", false);
        t.durationSec = o.optInt("dur", 0);
        return t;
    }
}