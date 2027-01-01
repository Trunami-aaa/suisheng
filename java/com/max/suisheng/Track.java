package com.max.suisheng;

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
    public String cover;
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
}