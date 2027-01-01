package com.max.suisheng;

public class Lrc {
    public long[] times = new long[0];
    public String[] lines = new String[0];

    public int indexAt(long pos) {
        int idx = -1;
        for (int i = 0; i < times.length; i++) {
            if (times[i] <= pos) idx = i;
            else break;
        }
        return idx;
    }
}