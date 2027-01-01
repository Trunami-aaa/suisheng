package com.max.suisheng;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Engine {
    private final Store store;
    private final Random rnd = new Random();
    public final List<Track> pool = new ArrayList<Track>();

    public Engine(Store s) {
        this.store = s;
    }

    public void loadCharts() {
        pool.clear();
        Netease.fetchCharts(pool);
    }

    public Track pick() {
        if (pool.isEmpty()) return null;
        Track best = null;
        double bestScore = -1e9;
        for (int i = 0; i < pool.size(); i++) {
            Track t = pool.get(i);
            double hot = t.total > 0 ? (1.0 - (double) (t.rank - 1) / t.total) : 0.5;
            double aff = store.affinity(t);
            double fresh = store.seenBefore(t.key()) ? 0 : 0.12;
            double noise = rnd.nextDouble() * 0.2;
            double penalty = store.recentContains(t.key()) ? 2.0 : 0;
            double score = hot * 0.45 + aff * 0.35 + noise + fresh - penalty;
            if (score > bestScore) { bestScore = score; best = t; }
        }
        return best;
    }
}