package com.superinstance.grandpattern;

import java.util.*;

/**
 * Gossip packet with TTL, decay, and log levels.
 */
public class Murmur {

    public enum Level { TRACE, DEBUG, INFO, WARN, ERROR }

    public String source;
    public String payload;
    public int ttl;
    public double decay;
    public Level level;
    public long createdAt;

    public Murmur(String source, String payload, int ttl, double decay, Level level) {
        this.source = source;
        this.payload = payload;
        this.ttl = ttl;
        this.decay = decay;
        this.level = level;
        this.createdAt = System.currentTimeMillis();
    }

    /** Apply one decay step, reducing TTL. Returns false if TTL <= 0. */
    public boolean tick() {
        ttl--;
        return ttl > 0;
    }

    /** Get current intensity — decreases as TTL decreases. */
    public double intensity() {
        if (ttl <= 0) return 0;
        // Use 1/decay so intensity drops over time (decay < 1 means 1/decay > 1, so power grows → we invert)
        // Simple model: intensity = ttl / initial_ttl * decay_factor
        return ttl * decay;
    }

    /** Create a decayed copy for forwarding. */
    public Murmur decayed() {
        Murmur m = new Murmur(source, payload, ttl, decay, level);
        m.createdAt = this.createdAt;
        m.tick();
        return m;
    }

    @Override
    public String toString() {
        return String.format("Murmur[%s|%s ttl=%d decay=%.2f %s]",
            source, level, ttl, decay, payload);
    }
}
