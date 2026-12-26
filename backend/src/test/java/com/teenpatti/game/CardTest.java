
package com.teenpatti.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void shouldCreateCardWithValidRankAndSuit() {
        Card card = new Card(10, Suit.SPADES);

        assertEquals(10, card.getRank());
        assertEquals(Suit.SPADES, card.getSuit());
    }

    @Test
    void shouldRejectRankBelowTwo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(1, Suit.HEARTS));
    }

    @Test
    void shouldRejectRankAboveFourteen() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(15, Suit.CLUBS));
    }

    @Test
    void shouldRejectNullSuit() {
        assertThrows(IllegalArgumentException.class,
                () -> new Card(10, null));
    }
}
