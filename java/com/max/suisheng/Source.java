package com.max.suisheng;
import java.util.ArrayList;
import java.util.List;
public class Source {
    public static List<String> resolveAll(Track t) {
        List<String> out = new ArrayList<String>();
        try {
            String u = Netease.resolve(t);
            if (u != null) out.add(u);
        } catch (Exception e) { }
        try {
            String u = Qq.resolve(t);
            if (u != null && !out.contains(u)) out.add(u);
        } catch (Exception e) { }
        try {
            String u = Kg.resolve(t);
            if (u != null && !out.contains(u)) out.add(u);
        } catch (Exception e) { }
        return out;
    }
}
