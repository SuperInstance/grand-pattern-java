package com.superinstance.grandpattern;

import java.util.*;

/**
 * Signal types, routing, and deadband filtering.
 */
public class Signal {

    public enum Type { CONTROL, DATA, ALERT, HEARTBEAT }

    public String source;
    public String target;
    public Type type;
    public double value;
    public long timestamp;

    public Signal(String source, String target, Type type, double value, long timestamp) {
        this.source = source;
        this.target = target;
        this.type = type;
        this.value = value;
        this.timestamp = timestamp;
    }

    /**
     * Signal router with deadband filtering.
     */
    public static class Router {
        private final double deadband;
        private final Map<String, Double> lastValues = new HashMap<>();
        private final List<Signal> history = new ArrayList<>();

        public Router(double deadband) {
            this.deadband = deadband;
        }

        /** Send a signal. Returns true if it passes deadband. */
        public boolean send(Signal signal) {
            String key = signal.source + "->" + signal.target;
            Double last = lastValues.get(key);
            boolean passes = (last == null) || Math.abs(signal.value - last) > deadband;
            if (passes) {
                lastValues.put(key, signal.value);
                history.add(signal);
            }
            return passes;
        }

        public List<Signal> getHistory() {
            return Collections.unmodifiableList(history);
        }

        public int routeCount() {
            return history.size();
        }
    }
}
