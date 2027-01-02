package com.max.suisheng;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Source {
    public static final String NETEASE = "网易云";
    public static final String QQ = "QQ音乐";
    public static final String BILI = "哔哩";

    public static final String[] ALL = { NETEASE, QQ, BILI };

    public static String keyOf(String name) {
        if (NETEASE.equals(name)) return "src_netease";
        if (QQ.equals(name)) return "src_qq";
        return "src_bili";
    }

    public static Stream resolveOne(String name, Track t) {
        try {
            if (NETEASE.equals(name)) {
                String u = Netease.resolve(t);
                if (u != null && u.length() > 0) {
                    return new Stream(u, NETEASE).h("Referer", "https://music.163.com/");
                }
            } else if (QQ.equals(name)) {
                String u = Qq.resolve(t);
                if (u != null && u.length() > 0) return new Stream(u, QQ);
            } else if (BILI.equals(name)) {
                return Bili.resolve(t);
            }
        } catch (Exception e) { }
        return null;
    }

    public static List<Stream> resolveAll(Track t, Set<String> on) {
        List<Stream> out = new ArrayList<Stream>();
        for (int i = 0; i < ALL.length; i++) {
            String n = ALL[i];
            if (on != null && !on.contains(n)) continue;
            Stream s = resolveOne(n, t);
            if (s == null) continue;
            boolean dup = false;
            for (int k = 0; k < out.size(); k++) {
                if (out.get(k).url.equals(s.url)) dup = true;
            }
            if (!dup) out.add(s);
        }
        return out;
    }

    public static Stream findFirst(Track t, Set<String> on) {
        for (int i = 0; i < ALL.length; i++) {
            String n = ALL[i];
            if (on != null && !on.contains(n)) continue;
            Stream s = resolveOne(n, t);
            if (s != null) return s;
        }
        return null;
    }
}