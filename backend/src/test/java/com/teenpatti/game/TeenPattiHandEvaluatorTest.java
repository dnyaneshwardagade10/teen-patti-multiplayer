
package com.teenpatti.game;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class TeenPattiHandEvaluatorTest {

    private final TeenPattiHandEvaluator evaluator =
            new TeenPattiHandEvaluator();

    @Test
    void shouldIdentifyTrail() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(8, Suit.SPADES),
                new Card(8, Suit.HEARTS),
                new Card(8, Suit.DIAMONDS)
        ));

        assertEquals(HandCategory.TRAIL, result.getCategory());
    }

    @Test
    void shouldIdentifyPureSequence() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(7, Suit.SPADES),
                new Card(8, Suit.SPADES),
                new Card(9, Suit.SPADES)
        ));

        assertEquals(HandCategory.PURE_SEQUENCE, result.getCategory());
    }

    @Test
    void shouldIdentifySequence() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(4, Suit.SPADES),
                new Card(5, Suit.HEARTS),
                new Card(6, Suit.DIAMONDS)
        ));

        assertEquals(HandCategory.SEQUENCE, result.getCategory());
    }

    @Test
    void shouldIdentifyColor() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(14, Suit.HEARTS),
                new Card(11, Suit.HEARTS),
                new Card(8, Suit.HEARTS)
        ));

        assertEquals(HandCategory.COLOR, result.getCategory());
    }

    @Test
    void shouldIdentifyPair() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(13, Suit.SPADES),
                new Card(13, Suit.HEARTS),
                new Card(5, Suit.DIAMONDS)
        ));

        assertEquals(HandCategory.PAIR, result.getCategory());
    }

    @Test
    void shouldIdentifyHighCard() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(2, Suit.SPADES),
                new Card(7, Suit.HEARTS),
                new Card(11, Suit.DIAMONDS)
        ));

        assertEquals(HandCategory.HIGH_CARD, result.getCategory());
    }

    @Test
    void shouldTreatAceTwoThreeAsHighestSequence() {
        EvaluatedHand result = evaluator.evaluate(List.of(
                new Card(14, Suit.SPADES),
                new Card(2, Suit.HEARTS),
                new Card(3, Suit.DIAMONDS)
        ));

        assertEquals(HandCategory.SEQUENCE, result.getCategory());
        assertEquals(List.of(15), result.getTieBreakerRanks());
    }

    // Edge-case tests

    @Test
    void shouldRejectNullHand() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(null));
    }

    @Test
    void shouldRejectHandWithFewerThanThreeCards() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(List.of(
                        new Card(5, Suit.SPADES),
                        new Card(6, Suit.HEARTS)
                )));
    }

    @Test
    void shouldRejectHandWithMoreThanThreeCards() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(List.of(
                        new Card(5, Suit.SPADES),
                        new Card(6, Suit.HEARTS),
                        new Card(7, Suit.CLUBS),
                        new Card(8, Suit.DIAMONDS)
                )));
    }

    @Test
    void shouldRejectDuplicatePhysicalCards() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(List.of(
                        new Card(8, Suit.SPADES),
                        new Card(8, Suit.SPADES),
                        new Card(10, Suit.HEARTS)
                )));
    }

    @Test
    void shouldRejectNullCardInsideHand() {
        assertThrows(IllegalArgumentException.class,
                () -> evaluator.evaluate(Arrays.asList(
                        new Card(5, Suit.SPADES),
                        null,
                        new Card(7, Suit.CLUBS)
                )));
    }
}
