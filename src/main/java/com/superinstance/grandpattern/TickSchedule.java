package com.superinstance.grandpattern;

import java.util.*;

/**
 * Tick schedule with BPM, swing, and T-minus countdown events.
 */
public class TickSchedule {

    public double bpm;
    public double swing; // 0.0 to 1.0
    private long tickCount;
    private final List<TMinusEvent> events = new ArrayList<>();

    public TickSchedule(double bpm, double swing) {
        this.bpm = bpm;
        this.swing = swing;
        this.tickCount = 0;
    }

    public TickSchedule(double bpm) {
        this(bpm, 0.0);
    }

    /** Milliseconds per tick based on BPM. */
    public double msPerTick() {
        return 60000.0 / bpm;
    }

    /** Schedule a T-minus event. */
    public void schedule(String name, int ticksFromNow, Runnable action) {
        events.add(new TMinusEvent(name, tickCount + ticksFromNow, action));
    }

    /** Advance one tick, firing any due events. */
    public void tick() {
        tickCount++;
        Iterator<TMinusEvent> it = events.iterator();
        while (it.hasNext()) {
            TMinusEvent e = it.next();
            if (tickCount >= e.fireAt) {
                e.action.run();
                it.remove();
            }
        }
    }

    public long getTickCount() {
        return tickCount;
    }

    /** Get effective tick duration accounting for swing (alternating long/short). */
    public double effectiveMsPerTick() {
        double base = msPerTick();
        if (swing == 0) return base;
        boolean evenTick = (tickCount % 2 == 0);
        double swingAmount = base * swing * 0.5;
        return evenTick ? base + swingAmount : base - swingAmount;
    }

    public int pendingEventCount() {
        return events.size();
    }

    private static class TMinusEvent {
        final String name;
        final long fireAt;
        final Runnable action;

        TMinusEvent(String name, long fireAt, Runnable action) {
            this.name = name;
            this.fireAt = fireAt;
            this.action = action;
        }
    }
}
