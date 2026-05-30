package com.superinstance.grandpattern;

import java.util.*;

/**
 * Simple vector database for perception and prediction entries.
 */
public class VectorDb {

    private final List<double[]> vectors = new ArrayList<>();
    private final List<Long> timestamps = new ArrayList<>();

    public void insert(double[] vector, long timestamp) {
        vectors.add(Arrays.copyOf(vector, vector.length));
        timestamps.add(timestamp);
    }

    public int size() {
        return vectors.size();
    }

    public double[] get(int index) {
        return vectors.get(index);
    }

    public long getTimestamp(int index) {
        return timestamps.get(index);
    }

    public List<double[]> getAll() {
        return Collections.unmodifiableList(vectors);
    }

    /** Find the nearest neighbor by Euclidean distance. Returns index or -1 if empty. */
    public int nearest(double[] query) {
        if (vectors.isEmpty()) return -1;
        int best = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < vectors.size(); i++) {
            double d = euclidean(vectors.get(i), query);
            if (d < bestDist) {
                bestDist = d;
                best = i;
            }
        }
        return best;
    }

    /** Remove entries older than given threshold (by index from front). */
    public int trimBeforeTimestamp(long threshold) {
        int count = 0;
        while (!timestamps.isEmpty() && timestamps.get(0) < threshold) {
            vectors.remove(0);
            timestamps.remove(0);
            count++;
        }
        return count;
    }

    static double euclidean(double[] a, double[] b) {
        double sum = 0;
        int len = Math.min(a.length, b.length);
        for (int i = 0; i < len; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}
