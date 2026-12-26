
package com.teenpatti.game;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class TeenPattiHandEvaluator {

    public EvaluatedHand evaluate(List<Card> cards) {

        if (cards == null) {
            throw new IllegalArgumentException("Cards cannot be null");
        }

        if (cards.size() != 3) {
            throw new IllegalArgumentException(
                "A Teen Patti hand must contain exactly 3 cards"
            );
        }

        // Validate individual cards
        for (Card card : cards) {
            if (card == null) {
                throw new IllegalArgumentException(
                    "Hand cannot contain null cards"
                );
            }
        }

        // Check duplicate physical cards
        for (int i = 0; i < cards.size(); i++) {

            for (int j = i + 1; j < cards.size(); j++) {

                Card card1 = cards.get(i);
                Card card2 = cards.get(j);

                if (card1.getRank() == card2.getRank()
                        && card1.getSuit() == card2.getSuit()) {

                    throw new IllegalArgumentException(
                        "Duplicate cards are not allowed"
                    );
                }
            }
        }

        // Extract and sort ranks
        List<Integer> ranks = new ArrayList<>();

        for (Card card : cards) {
            ranks.add(card.getRank());
        }

        Collections.sort(ranks, Collections.reverseOrder());

        // Check Trail
        if (ranks.get(0).equals(ranks.get(1))
                && ranks.get(1).equals(ranks.get(2))) {

            return new EvaluatedHand(
                HandCategory.TRAIL,
                List.of(ranks.get(0))
            );
        }

        // Check same suit
        boolean sameSuit =
            cards.get(0).getSuit() == cards.get(1).getSuit()
            && cards.get(1).getSuit() == cards.get(2).getSuit();

        // Check normal sequence
        boolean normalSequence =
            ranks.get(0) - ranks.get(1) == 1
            && ranks.get(1) - ranks.get(2) == 1;

        // Special A-2-3 sequence
        boolean aceTwoThree =
            ranks.get(0) == 14
            && ranks.get(1) == 3
            && ranks.get(2) == 2;

        // Check Pure Sequence
        if (sameSuit && (normalSequence || aceTwoThree)) {

            int sequenceRank = aceTwoThree ? 15 : ranks.get(0);

            return new EvaluatedHand(
                HandCategory.PURE_SEQUENCE,
                List.of(sequenceRank)
            );
        }

        // Check Sequence
        if (normalSequence || aceTwoThree) {

            int sequenceRank = aceTwoThree ? 15 : ranks.get(0);

            return new EvaluatedHand(
                HandCategory.SEQUENCE,
                List.of(sequenceRank)
            );
        }

        // Check Color
        if (sameSuit) {

            return new EvaluatedHand(
                HandCategory.COLOR,
                ranks
            );
        }

        // Check Pair
        if (ranks.get(0).equals(ranks.get(1))) {

            return new EvaluatedHand(
                HandCategory.PAIR,
                List.of(ranks.get(0), ranks.get(2))
            );

        } else if (ranks.get(1).equals(ranks.get(2))) {

            return new EvaluatedHand(
                HandCategory.PAIR,
                List.of(ranks.get(1), ranks.get(0))
            );
        }

        // Default: High Card
        return new EvaluatedHand(
            HandCategory.HIGH_CARD,
            ranks
        );
    }
}
