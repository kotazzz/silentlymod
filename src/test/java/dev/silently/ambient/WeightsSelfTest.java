package dev.silently.ambient;

import java.util.Random;

public final class WeightsSelfTest {
    private WeightsSelfTest() {
    }

    public static void main(String[] args) {
        int[] weights = {1, 0, 3};
        if (Weights.total(weights) != 4) {
            throw new AssertionError("total");
        }
        if (Weights.index(weights, 0) != 0 || Weights.index(weights, 1) != 2 || Weights.index(weights, 3) != 2) {
            throw new AssertionError("index");
        }
        if (Weights.index(new int[] {0, 0}, 0) != -1) {
            throw new AssertionError("empty");
        }
        int[] counts = new int[3];
        Random random = new Random(1);
        for (int i = 0; i < 4000; i++) {
            counts[Weights.index(weights, random.nextInt(4))]++;
        }
        if (counts[1] != 0 || counts[0] < 700 || counts[2] < 2500) {
            throw new AssertionError("distribution " + counts[0] + " " + counts[2]);
        }
    }
}
