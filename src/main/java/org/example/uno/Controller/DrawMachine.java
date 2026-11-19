package org.example.uno.Controller;

import java.util.Random;

public class DrawMachine {
    private static final int[] OUTPUT_DRAW_TWO = {0,1,2,4};
    private static final int[] WEIGHTS_DRAW_TWO = {2,2,3,3};
    private static final int[] OUTPUT_DRAW_FOUR = {0,2,4,6};
    private static final int[] WEIGHTS_DRAW_FOUR = {1,2,3,4};

    private final Random random;

    public DrawMachine() {
        this(new Random());
    }
    public DrawMachine(Random random) {
        if(random == null) {
            throw new IllegalArgumentException("random cant be null");
        }
        this.random = random;
    }

    public int roll(int lastPenaltyValue) {
        switch (lastPenaltyValue) {
            case 2:
                return pick(OUTPUT_DRAW_TWO, WEIGHTS_DRAW_TWO);

            case 4:
                return pick(OUTPUT_DRAW_FOUR, WEIGHTS_DRAW_FOUR);

            default:
                throw new IllegalArgumentException("penalty value must be 2 or 4");
        }
    }

    public int pick(int[] outputs, int[] weights) {
        validate(outputs, weights);
        int[] prefix = buildPrefixSum(weights);
        int total = prefix[prefix.length - 1];

        int r = random.nextInt(total);
        for(int i=0; i<prefix.length; i++) {
            if(r < prefix[i]) return outputs[i];
        }
        throw new IllegalStateException("no output selected");
    }

    private int[] buildPrefixSum(int[] weights) {
        int[] prefix = new int[weights.length];
        int sum = 0;
        for(int i=0; i<weights.length; i++) {
            sum += weights[i];
            prefix[i] = sum;
        }
        return prefix;
    }

    private void validate(int[] outputs, int[] weights) {
        if(outputs == null || weights == null || outputs.length == 0 || outputs.length != weights.length) {
            throw new IllegalArgumentException("outputs and weights must be non-empty and equal length");
        }
        int total = 0;
        for(int weight : weights) {
            if(weight < 0) {
                throw new IllegalArgumentException("weight cant be nagative");
            }
            total += weight;
        }
        if(total == 0) {
            throw new IllegalArgumentException("sum of weights cant be zero");
        }
    }
}
