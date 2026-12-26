
package com.teenpatti.game;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HandComparatorTest {

    private final HandComparator comparator = new HandComparator();

    @Test
    void shouldRankTrailAbovePureSequence() {
        EvaluatedHand trail =
                new EvaluatedHand(HandCategory.TRAIL, List.of(8));

        EvaluatedHand pureSequence =
                new EvaluatedHand(HandCategory.PURE_SEQUENCE, List.of(14));

        assertTrue(comparator.compare(trail, pureSequence) > 0);
    }

    @Test
    void shouldRankPureSequenceAboveSequence() {
        EvaluatedHand pureSequence =
                new EvaluatedHand(HandCategory.PURE_SEQUENCE, List.of(14));

        EvaluatedHand sequence =
                new EvaluatedHand(HandCategory.SEQUENCE, List.of(13));

        assertTrue(comparator.compare(pureSequence, sequence) > 0);
    }

    @Test
    void shouldComparePairUsingTieBreakerRanks() {
        EvaluatedHand pair1 =
                new EvaluatedHand(HandCategory.PAIR, List.of(13, 5));

        EvaluatedHand pair2 =
                new EvaluatedHand(HandCategory.PAIR, List.of(13, 9));

        assertTrue(comparator.compare(pair1, pair2) < 0);
    }

    @Test
    void shouldIdentifyEqualHands() {
        EvaluatedHand hand1 =
                new EvaluatedHand(HandCategory.COLOR, List.of(14, 11, 8));

        EvaluatedHand hand2 =
                new EvaluatedHand(HandCategory.COLOR, List.of(14, 11, 8));

        assertEquals(0, comparator.compare(hand1, hand2));
    }

    @Test
    void shouldRankAceTwoThreeAboveAceKingQueen() {
        EvaluatedHand aceTwoThree =
                new EvaluatedHand(HandCategory.SEQUENCE, List.of(15));

        EvaluatedHand aceKingQueen =
                new EvaluatedHand(HandCategory.SEQUENCE, List.of(14));

        assertTrue(comparator.compare(aceTwoThree, aceKingQueen) > 0);
    }

    @Test
    void shouldRejectNullFirstHand() {
        EvaluatedHand hand =
                new EvaluatedHand(HandCategory.TRAIL, List.of(8));

        assertThrows(IllegalArgumentException.class,
                () -> comparator.compare(null, hand));
    }

    @Test
    void shouldRejectNullSecondHand() {
        EvaluatedHand hand =
                new EvaluatedHand(HandCategory.TRAIL, List.of(8));

        assertThrows(IllegalArgumentException.class,
                () -> comparator.compare(hand, null));
    }
}
