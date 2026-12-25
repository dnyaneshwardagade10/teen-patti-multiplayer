package com.teenpatti.game;

public class Card {
    private final int rank;
    private final Suit suit;

    public Card(int rank, Suit suit) {
        if (rank < 2 || rank > 14) {
            throw new IllegalArgumentException("Invalid card rank");
        }

        if (suit == null) {
            throw new IllegalArgumentException("Suit cannot be null");
        }

        this.rank = rank;
        this.suit = suit;
    }

    public int getRank() {
        return rank;
    }

    public Suit getSuit() {
        return suit;
    }
}