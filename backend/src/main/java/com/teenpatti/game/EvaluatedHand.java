package com.teenpatti.game;

import java.util.List;

public class EvaluatedHand {

    private final HandCategory category;
    private final List<Integer> tieBreakerRanks;

    public EvaluatedHand(HandCategory category, List<Integer> tieBreakerRanks) {

        if (category == null) {
            throw new IllegalArgumentException("Hand category cannot be null");
        }

        if (tieBreakerRanks == null) {
            throw new IllegalArgumentException("Tie breaker ranks cannot be null");
        }

        this.category = category;
        this.tieBreakerRanks = List.copyOf(tieBreakerRanks);
    }

    public HandCategory getCategory() {
        return category;
    }

    public List<Integer> getTieBreakerRanks() {
        return tieBreakerRanks;
    }
}