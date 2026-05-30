package com.superinstance.grandpattern;

import java.util.*;

/**
 * Joint-Embedding Predictive Architecture — lightweight prediction engine.
 */
public class Jepa {

    public VectorDb dbIn;
    public VectorDb dbOut;
    public int window;

    private double[] lastPrediction;
    private int conservationBaseline = -1;

    public Jepa(int window) {
        this.window = window;
        this.dbIn = new VectorDb();
        this.dbOut = new VectorDb();
    }

    public Jepa() {
        this(10);
    }

    /** Perceive incoming data, store in both dbs. */
    public void perceive(double[] data, long timestamp) {
        dbIn.insert(data, timestamp);
        // Out db gets a shifted version for prediction context
        double[] outVec = new double[data.length];
        for (int i = 0; i < data.length; i++) {
            outVec[i] = data[i] * 0.95 + 0.01; // slight transform
        }
        dbOut.insert(outVec, timestamp + 1);
        if (conservationBaseline < 0) {
            conservationBaseline = dbIn.size();
        }
    }

    /** Predict next vector based on recent window. */
    public double[] predict() {
        int n = dbIn.size();
        if (n == 0) return new double[0];

        int start = Math.max(0, n - window);
        int count = n - start;
        int dims = dbIn.get(start).length;
        double[] result = new double[dims];

        // Weighted average with recency bias
        double totalWeight = 0;
        for (int i = start; i < n; i++) {
            double w = 1.0 + (i - start); // linear recency
            double[] v = dbIn.get(i);
            for (int d = 0; d < dims; d++) {
                result[d] += w * v[d];
            }
            totalWeight += w;
        }
        for (int d = 0; d < dims; d++) {
            result[d] /= totalWeight;
        }

        lastPrediction = result;
        return Arrays.copyOf(result, result.length);
    }

    /** Surprise = Euclidean distance between two vectors. */
    public double surprise(double[] a, double[] b) {
        return VectorDb.euclidean(a, b);
    }

    /**
     * Check conservation: total count in both dbs should be within tolerance
     * of the baseline ratio.
     */
    public boolean checkConservation(int tolerance) {
        if (conservationBaseline < 0) return true;
        int diff = Math.abs(dbIn.size() - dbOut.size());
        return diff <= tolerance;
    }

    /** Garbage collect entries below energy threshold. */
    public void gc(double threshold) {
        // Remove low-energy entries from front of dbIn
        while (dbIn.size() > 0) {
            double[] v = dbIn.get(0);
            double energy = 0;
            for (double d : v) energy += d * d;
            energy = Math.sqrt(energy);
            if (energy < threshold && dbIn.size() > window) {
                dbIn.trimBeforeTimestamp(dbIn.getTimestamp(0) + 1);
                if (dbOut.size() > 0) {
                    dbOut.trimBeforeTimestamp(dbOut.getTimestamp(0) + 1);
                }
            } else {
                break;
            }
        }
    }
}
