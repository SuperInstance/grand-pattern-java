package com.superinstance.grandpattern;

import java.util.*;

/**
 * CellGraph: composes all components — tick/gossip/route/fleet operations.
 */
public class CellGraph {

    public final Map<String, Room> rooms = new LinkedHashMap<>();
    public final List<String[]> edges = new ArrayList<>();
    public double bpm;
    private long tickCount = 0;
    private final Signal.Router router;

    public CellGraph(double bpm, double deadband) {
        this.bpm = bpm;
        this.router = new Signal.Router(deadband);
    }

    public CellGraph(double bpm) {
        this(bpm, 0.01);
    }

    public CellGraph() {
        this(120.0);
    }

    public void addRoom(String name) {
        rooms.put(name, new Room(name));
    }

    public void addRoom(String name, Vibe vibe) {
        rooms.put(name, new Room(name, vibe));
    }

    public void addEdge(String from, String to) {
        edges.add(new String[]{from, to});
    }

    /** Get neighbors of a room. */
    public List<String> neighbors(String roomName) {
        List<String> result = new ArrayList<>();
        for (String[] e : edges) {
            if (e[0].equals(roomName)) result.add(e[1]);
            else if (e[1].equals(roomName)) result.add(e[0]);
        }
        return result;
    }

    /** Advance one tick: tick all rooms, diffuse vibes across edges. */
    public void tick() {
        tickCount++;

        // Tick all rooms
        for (Room room : rooms.values()) {
            room.tick(tickCount);
        }

        // Diffuse vibes across edges
        Map<String, double[]> newDims = new HashMap<>();
        for (String name : rooms.keySet()) {
            newDims.put(name, Arrays.copyOf(rooms.get(name).vibe.dims, Vibe.DIMS));
        }

        double diffCoeff = 0.1;
        for (String[] edge : edges) {
            Room a = rooms.get(edge[0]);
            Room b = rooms.get(edge[1]);
            if (a == null || b == null) continue;
            for (int i = 0; i < Vibe.DIMS; i++) {
                double da = diffCoeff * (b.vibe.dims[i] - a.vibe.dims[i]);
                double db = diffCoeff * (a.vibe.dims[i] - b.vibe.dims[i]);
                newDims.get(edge[0])[i] += da;
                newDims.get(edge[1])[i] += db;
            }
        }

        for (Map.Entry<String, double[]> entry : newDims.entrySet()) {
            rooms.get(entry.getKey()).vibe = new Vibe(entry.getValue());
        }
    }

    /** Gossip: propagate murmurs across edges. */
    public void gossip() {
        List<Murmur> toAdd = new ArrayList<>();
        for (String[] edge : edges) {
            Room from = rooms.get(edge[0]);
            Room to = rooms.get(edge[1]);
            if (from == null || to == null) continue;
            for (Murmur m : from.murmurs) {
                if (m.ttl > 1) {
                    toAdd.add(new Murmur(m.source, m.payload, m.ttl - 1, m.decay, m.level));
                }
            }
            // Bidirectional
            for (Murmur m : to.murmurs) {
                if (m.ttl > 1) {
                    toAdd.add(new Murmur(m.source, m.payload, m.ttl - 1, m.decay, m.level));
                }
            }
        }
        // We can't modify during iteration above, but we can add to destination rooms
        // Actually we need per-room tracking. Let's simplify:
        for (String[] edge : edges) {
            Room from = rooms.get(edge[0]);
            Room to = rooms.get(edge[1]);
            if (from != null && to != null) {
                for (Murmur m : new ArrayList<>(from.murmurs)) {
                    if (m.ttl > 1) to.addMurmur(m.decayed());
                }
                for (Murmur m : new ArrayList<>(to.murmurs)) {
                    if (m.ttl > 1) from.addMurmur(m.decayed());
                }
            }
        }
    }

    /** Compute fleet-wide average vibe. */
    public Vibe fleetVibe() {
        if (rooms.isEmpty()) return Vibe.zeros();
        double[] avg = new double[Vibe.DIMS];
        for (Room room : rooms.values()) {
            for (int i = 0; i < Vibe.DIMS; i++) {
                avg[i] += room.vibe.dims[i];
            }
        }
        for (int i = 0; i < Vibe.DIMS; i++) {
            avg[i] /= rooms.size();
        }
        return new Vibe(avg);
    }

    /** Compute fleet-wide surprise (average prediction error). */
    public double fleetSurprise() {
        if (rooms.isEmpty()) return 0;
        double total = 0;
        for (Room room : rooms.values()) {
            double[] pred = room.jepa.predict();
            if (pred.length > 0) {
                total += room.jepa.surprise(room.vibe.dims, pred);
            }
        }
        return total / rooms.size();
    }

    /** Detect rooms whose vibe energy exceeds threshold. */
    public List<String> detectAnomaly(double threshold) {
        List<String> anomalies = new ArrayList<>();
        Vibe fleet = fleetVibe();
        for (Map.Entry<String, Room> entry : rooms.entrySet()) {
            double dist = entry.getValue().vibe.distance(fleet);
            if (dist > threshold) {
                anomalies.add(entry.getKey());
            }
        }
        return anomalies;
    }

    public long getTickCount() {
        return tickCount;
    }
}
