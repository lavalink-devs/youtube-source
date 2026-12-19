package dev.lavalink.youtube.oauth;

import java.util.HashMap;
import java.util.Random;

public class Dice<T> {
    private final HashMap<T, Integer> indices;
    private final Random rng;
    private boolean random;

    public Dice(int count) {
        this.indices = new HashMap<>(count);
        this.rng = new Random();
    }

    public void setRandom(boolean random) {
        this.random = random;
    }

    public synchronized int roll(T kind, int maximum) {
        if (maximum <= 1) {
            indices.put(kind, 0);
            return 0;
        }

        int current = indices.getOrDefault(kind, 0) % maximum;
        int next;

        if (random) {
            next = rng.nextInt(maximum - 1);
            if (next >= current) next++;
        } else {
            next = (current + 1) % maximum;
        }

        indices.put(kind, next);
        return next;
    }
}
