package com.max.suisheng;

import java.util.HashMap;
import java.util.Map;

public class Stream {
    public final String url;
    public final String src;
    public final Map<String, String> headers = new HashMap<String, String>();

    public Stream(String url, String src) {
        this.url = url;
        this.src = src;
    }

    public Stream h(String k, String v) {
        headers.put(k, v);
        return this;
    }
}