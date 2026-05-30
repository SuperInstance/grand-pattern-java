package com.superinstance.grandpattern;

import java.util.*;

/**
 * Room: composes Vibe + Jepa + Murmur collection.
 */
public class Room {

    public final String name;
    public Vibe vibe;
    public Jepa jepa;
    public final List<Murmur> murmurs = new ArrayList<>();

    public Room(String name) {
        this.name = name;
        this.vibe = Vibe.zeros();
        this.jepa = new Jepa();
    }

    public Room(String name, Vibe vibe) {
        this.name = name;
        this.vibe = vibe;
        this.jepa = new Jepa();
    }

    /** Add a murmur to this room. */
    public void addMurmur(Murmur m) {
        murmurs.add(m);
    }

    /** Tick: decay murmurs, perceive vibe into jepa, predict. */
    public void tick(long timestamp) {
        // Decay murmurs
        Iterator<Murmur> it = murmurs.iterator();
        while (it.hasNext()) {
            if (!it.next().tick()) {
                it.remove();
            }
        }
        // Perceive current vibe
        jepa.perceive(vibe.dims, timestamp);
    }

    /** Get average murmur intensity. */
    public double murmurIntensity() {
        if (murmurs.isEmpty()) return 0;
        double sum = 0;
        for (Murmur m : murmurs) sum += m.intensity();
        return sum / murmurs.size();
    }
}
