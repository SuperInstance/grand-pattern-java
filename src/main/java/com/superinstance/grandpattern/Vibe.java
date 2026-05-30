package com.superinstance.grandpattern;

import java.util.Arrays;
import java.util.Locale;

/**
 * 16-dimensional vibe vector with blend, diffuse, description, and energy operations.
 */
public class Vibe {

    public static final int DIMS = 16;
    private static final String[] DIM_NAMES = {
        "warmth", "brightness", "tension", "density", "rhythm", "chaos",
        "harmony", "depth", "motion", "warmth2", "clarity", "resonance",
        "urgency", "novelty", "cohesion", "spark"
    };

    public double[] dims;

    public Vibe() {
        this.dims = new double[DIMS];
    }

    public Vibe(double[] dims) {
        if (dims == null || dims.length != DIMS) {
            throw new IllegalArgumentException("dims must be length " + DIMS);
        }
        this.dims = Arrays.copyOf(dims, DIMS);
    }

    public static Vibe random() {
        double[] d = new double[DIMS];
        for (int i = 0; i < DIMS; i++) {
            d[i] = Math.random();
        }
        return new Vibe(d);
    }

    public static Vibe zeros() {
        return new Vibe();
    }

    /** Linear interpolation: this * (1 - ratio) + other * ratio. */
    public Vibe blend(Vibe other, double ratio) {
        double[] result = new double[DIMS];
        for (int i = 0; i < DIMS; i++) {
            result[i] = this.dims[i] * (1.0 - ratio) + other.dims[i] * ratio;
        }
        return new Vibe(result);
    }

    /** Euclidean distance. */
    public double distance(Vibe other) {
        double sum = 0;
        for (int i = 0; i < DIMS; i++) {
            double diff = this.dims[i] - other.dims[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    /**
     * Weighted diffusion toward neighbors.
     * result = this + coeff * sum(weight_i * (neighbor_i - this))
     */
    public Vibe diffuse(Vibe[] neighbors, double[] weights, double coeff) {
        if (neighbors == null || weights == null || neighbors.length != weights.length) {
            throw new IllegalArgumentException("neighbors and weights must have same length");
        }
        double[] result = Arrays.copyOf(this.dims, DIMS);
        for (int n = 0; n < neighbors.length; n++) {
            for (int i = 0; i < DIMS; i++) {
                result[i] += coeff * weights[n] * (neighbors[n].dims[i] - this.dims[i]);
            }
        }
        return new Vibe(result);
    }

    /** Qualitative human-readable description of the vibe. */
    public String qualitativeDescription() {
        StringBuilder sb = new StringBuilder();
        // Find top 3 dimensions
        int[] top = new int[3];
        double[] topVal = new double[3];
        for (int i = 0; i < DIMS; i++) {
            for (int t = 0; t < 3; t++) {
                if (dims[i] > topVal[t]) {
                    // shift down
                    for (int s = 2; s > t; s--) {
                        top[s] = top[s - 1];
                        topVal[s] = topVal[s - 1];
                    }
                    top[t] = i;
                    topVal[t] = dims[i];
                    break;
                }
            }
        }
        String[] qualifiers = {"low", "moderate", "high", "intense"};
        for (int t = 0; t < 3; t++) {
            if (t > 0) sb.append(", ");
            int qi = Math.min(3, (int) (topVal[t] * 4));
            sb.append(qualifiers[qi]).append(" ").append(DIM_NAMES[top[t]]);
        }
        return sb.toString();
    }

    /** L2 norm (energy of the vibe). */
    public double energy() {
        double sum = 0;
        for (int i = 0; i < DIMS; i++) {
            sum += dims[i] * dims[i];
        }
        return Math.sqrt(sum);
    }

    @Override
    public String toString() {
        return "Vibe" + Arrays.toString(dims);
    }
}
