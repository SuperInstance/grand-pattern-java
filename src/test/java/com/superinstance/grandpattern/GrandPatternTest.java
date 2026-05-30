package com.superinstance.grandpattern;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

public class GrandPatternTest {

    // === Vibe Tests (1-5) ===

    @Test // 1
    public void testVibeCreate() {
        double[] dims = new double[16];
        for (int i = 0; i < 16; i++) dims[i] = i * 0.1;
        Vibe v = new Vibe(dims);
        assertEquals(16, v.dims.length);
        assertEquals(0.5, v.dims[5], 0.001);
    }

    @Test // 2
    public void testVibeBlend() {
        double[] a = new double[16];
        double[] b = new double[16];
        for (int i = 0; i < 16; i++) { a[i] = 0.0; b[i] = 1.0; }
        Vibe va = new Vibe(a);
        Vibe vb = new Vibe(b);
        Vibe blended = va.blend(vb, 0.5);
        for (int i = 0; i < 16; i++) {
            assertEquals(0.5, blended.dims[i], 0.001);
        }
    }

    @Test // 3
    public void testVibeDistance() {
        Vibe va = new Vibe(new double[16]);
        double[] b = new double[16];
        b[0] = 3.0;
        b[1] = 4.0;
        Vibe vb = new Vibe(b);
        assertEquals(5.0, va.distance(vb), 0.001); // 3-4-5 triangle
    }

    @Test // 4
    public void testVibeDiffuse() {
        Vibe center = new Vibe(new double[16]);
        double[] n = new double[16];
        for (int i = 0; i < 16; i++) n[i] = 1.0;
        Vibe neighbor = new Vibe(n);
        Vibe result = center.diffuse(new Vibe[]{neighbor}, new double[]{1.0}, 0.5);
        for (int i = 0; i < 16; i++) {
            assertEquals(0.5, result.dims[i], 0.001);
        }
    }

    @Test // 5
    public void testVibeDescription() {
        double[] dims = new double[16];
        dims[2] = 0.9; // tension
        dims[5] = 0.8; // chaos
        dims[0] = 0.7; // warmth
        Vibe v = new Vibe(dims);
        String desc = v.qualitativeDescription();
        assertNotNull(desc);
        assertTrue(desc.contains("tension"));
    }

    @Test // bonus
    public void testVibeEnergy() {
        double[] dims = new double[16];
        dims[0] = 3.0;
        dims[1] = 4.0;
        Vibe v = new Vibe(dims);
        assertEquals(5.0, v.energy(), 0.001);
    }

    // === Jepa Tests (6-10) ===

    @Test // 6
    public void testJepaPerceive() {
        Jepa j = new Jepa(5);
        j.perceive(new double[]{1.0, 2.0, 3.0}, 1L);
        j.perceive(new double[]{4.0, 5.0, 6.0}, 2L);
        assertEquals(2, j.dbIn.size());
        assertEquals(2, j.dbOut.size());
    }

    @Test // 7
    public void testJepaPredict() {
        Jepa j = new Jepa(5);
        j.perceive(new double[]{1.0, 1.0}, 1L);
        j.perceive(new double[]{2.0, 2.0}, 2L);
        j.perceive(new double[]{3.0, 3.0}, 3L);
        double[] pred = j.predict();
        assertEquals(2, pred.length);
        // Should be weighted toward recent values (closer to 3.0 than 1.0)
        assertTrue(pred[0] > 1.5);
    }

    @Test // 8
    public void testJepaSurprise() {
        Jepa j = new Jepa();
        double[] a = {0, 0, 0};
        double[] b = {3, 4, 0};
        double s = j.surprise(a, b);
        assertEquals(5.0, s, 0.001);
    }

    @Test // 9
    public void testJepaConservation() {
        Jepa j = new Jepa();
        j.perceive(new double[]{1.0}, 1L);
        j.perceive(new double[]{2.0}, 2L);
        // Both dbs should have 2 entries
        assertTrue(j.checkConservation(1));
    }

    @Test // 10
    public void testJepaGc() {
        Jepa j = new Jepa(1);
        j.perceive(new double[]{0.001}, 1L); // low energy
        j.perceive(new double[]{5.0}, 2L);   // high energy
        j.gc(0.1);
        // Low-energy entry should be removed if > window
        assertTrue(j.dbIn.size() >= 1);
    }

    // === Murmur Tests (11-13) ===

    @Test // 11
    public void testMurmurCreate() {
        Murmur m = new Murmur("room1", "hello", 5, 0.9, Murmur.Level.INFO);
        assertEquals("room1", m.source);
        assertEquals(5, m.ttl);
        assertEquals(Murmur.Level.INFO, m.level);
    }

    @Test // 12
    public void testMurmurDecay() {
        Murmur m = new Murmur("room1", "test", 3, 0.5, Murmur.Level.DEBUG);
        assertTrue(m.tick());
        assertEquals(2, m.ttl);
        assertTrue(m.tick());
        assertEquals(1, m.ttl);
        assertFalse(m.tick()); // TTL hits 0
    }

    @Test // 13
    public void testMurmurIntensity() {
        Murmur m = new Murmur("r", "x", 4, 0.8, Murmur.Level.INFO);
        double i1 = m.intensity();
        m.tick();
        double i2 = m.intensity();
        assertTrue(i2 < i1); // intensity decreases
    }

    // === TickSchedule Tests (14-15) ===

    @Test // 14
    public void testTickSchedule() {
        TickSchedule ts = new TickSchedule(120.0, 0.0);
        assertEquals(500.0, ts.msPerTick(), 0.001);
        ts.tick();
        ts.tick();
        assertEquals(2, ts.getTickCount());
    }

    @Test // 15
    public void testTickScheduleTempo() {
        TickSchedule ts = new TickSchedule(60.0, 0.5);
        assertEquals(1000.0, ts.msPerTick(), 0.001);
        // Swing should make alternating ticks different
        ts.tick();
        double even = ts.effectiveMsPerTick();
        ts.tick();
        double odd = ts.effectiveMsPerTick();
        assertNotEquals(even, odd, 0.01);
    }

    @Test // bonus: t-minus events
    public void testTickScheduleTMinus() {
        TickSchedule ts = new TickSchedule(120);
        final int[] fired = {0};
        ts.schedule("test", 3, () -> fired[0]++);
        ts.tick();
        assertEquals(0, fired[0]);
        ts.tick();
        assertEquals(0, fired[0]);
        ts.tick();
        assertEquals(1, fired[0]);
        assertEquals(0, ts.pendingEventCount());
    }

    // === Signal/Router Tests (16-17) ===

    @Test // 16
    public void testRouterSend() {
        Signal.Router router = new Signal.Router(0.1);
        Signal s1 = new Signal("a", "b", Signal.Type.DATA, 1.0, 1L);
        assertTrue(router.send(s1));
        assertEquals(1, router.routeCount());
    }

    @Test // 17
    public void testRouterDeadband() {
        Signal.Router router = new Signal.Router(0.5);
        assertTrue(router.send(new Signal("a", "b", Signal.Type.DATA, 1.0, 1L)));
        assertFalse(router.send(new Signal("a", "b", Signal.Type.DATA, 1.2, 2L))); // within deadband
        assertTrue(router.send(new Signal("a", "b", Signal.Type.DATA, 2.0, 3L)));  // exceeds deadband
        assertEquals(2, router.routeCount());
    }

    // === CellGraph Tests (18-20+) ===

    @Test // 18
    public void testCellGraphTick() {
        CellGraph cg = new CellGraph(120);
        cg.addRoom("A");
        cg.addRoom("B");
        cg.addEdge("A", "B");

        double[] dimsA = new double[16]; dimsA[0] = 1.0;
        double[] dimsB = new double[16];
        cg.rooms.get("A").vibe = new Vibe(dimsA);
        cg.rooms.get("B").vibe = new Vibe(dimsB);

        cg.tick();
        // After diffusion, B should have gained some warmth
        assertTrue(cg.rooms.get("B").vibe.dims[0] > 0);
    }

    @Test // 19
    public void testCellGraphGossip() {
        CellGraph cg = new CellGraph(120);
        cg.addRoom("A");
        cg.addRoom("B");
        cg.addEdge("A", "B");

        cg.rooms.get("A").addMurmur(new Murmur("A", "gossip!", 5, 0.9, Murmur.Level.INFO));
        cg.gossip();
        assertTrue(cg.rooms.get("B").murmurs.size() > 0);
    }

    @Test // 20
    public void testCellGraphFleetVibe() {
        CellGraph cg = new CellGraph(120);
        double[] a = new double[16]; a[0] = 0.0;
        double[] b = new double[16]; b[0] = 1.0;
        cg.addRoom("A", new Vibe(a));
        cg.addRoom("B", new Vibe(b));
        Vibe fleet = cg.fleetVibe();
        assertEquals(0.5, fleet.dims[0], 0.001);
    }

    @Test // 21
    public void testCellGraphAnomaly() {
        CellGraph cg = new CellGraph(120);
        double[] a = new double[16]; a[0] = 0.5; a[1] = 0.5;
        double[] b = new double[16]; b[0] = 0.5; b[1] = 0.5;
        double[] c = new double[16]; c[0] = 0.5; c[1] = 0.5;
        double[] d = new double[16]; d[0] = 10.0;
        cg.addRoom("A", new Vibe(a));
        cg.addRoom("B", new Vibe(b));
        cg.addRoom("C", new Vibe(c));
        cg.addRoom("D", new Vibe(d));
        List<String> anomalies = cg.detectAnomaly(3.5);
        assertTrue(anomalies.contains("D"));
        assertFalse(anomalies.contains("A"));
        assertFalse(anomalies.contains("B"));
    }

    @Test // 22
    public void testCellGraphFleetSurprise() {
        CellGraph cg = new CellGraph(120);
        cg.addRoom("A");
        // With no data, surprise should be 0
        assertEquals(0.0, cg.fleetSurprise(), 0.001);
    }

    @Test // 23
    public void testCellGraphNeighbors() {
        CellGraph cg = new CellGraph(120);
        cg.addRoom("A");
        cg.addRoom("B");
        cg.addRoom("C");
        cg.addEdge("A", "B");
        cg.addEdge("A", "C");
        List<String> neighbors = cg.neighbors("A");
        assertEquals(2, neighbors.size());
        assertTrue(neighbors.contains("B"));
        assertTrue(neighbors.contains("C"));
    }
}
