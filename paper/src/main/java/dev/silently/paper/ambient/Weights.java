package dev.silently.paper.ambient;

public final class Weights {
    private Weights() {
    }

    public static int index(int[] weights, int roll) {
        for (int i = 0; i < weights.length; i++) {
            int weight = weights[i];
            if (weight <= 0) {
                continue;
            }
            roll -= weight;
            if (roll < 0) {
                return i;
            }
        }
        return -1;
    }

    public static int total(int[] weights) {
        int total = 0;
        for (int weight : weights) {
            if (weight > 0) {
                total += weight;
            }
        }
        return total;
    }
}