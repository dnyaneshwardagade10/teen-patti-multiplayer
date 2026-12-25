
package com.teenpatti.game;

import java.util.List;

public class HandComparator {

    public int compare(EvaluatedHand hand1, EvaluatedHand hand2) {

        if (hand1 == null || hand2 == null) {
            throw new IllegalArgumentException("Hands cannot be null");
        }

        // Compare hand categories
        int category1 = getCategoryStrength(hand1.getCategory());
        int category2 = getCategoryStrength(hand2.getCategory());

        if (category1 != category2) {
            return Integer.compare(category1, category2);
        }

        // Compare tie-breaker ranks
        List<Integer> ranks1 = hand1.getTieBreakerRanks();
        List<Integer> ranks2 = hand2.getTieBreakerRanks();

        if (ranks1.size() != ranks2.size()) {
            throw new IllegalArgumentException(
                "Tie-breaker ranks must have equal sizes"
            );
        }

        for (int i = 0; i < ranks1.size(); i++) {

            int comparison = Integer.compare(
                ranks1.get(i),
                ranks2.get(i)
            );

            if (comparison != 0) {
                return comparison;
            }
        }

        return 0;
    }

    private int getCategoryStrength(HandCategory category) {

        return switch (category) {
            case TRAIL -> 6;
            case PURE_SEQUENCE -> 5;
            case SEQUENCE -> 4;
            case COLOR -> 3;
            case PAIR -> 2;
            case HIGH_CARD -> 1;
        };
    }
}
