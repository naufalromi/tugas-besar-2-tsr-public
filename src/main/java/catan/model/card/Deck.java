package catan.model.card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import catan.api.ExperimentCard;

public class Deck {
    private final List<ExperimentCard> cards = new ArrayList<>();

    public Deck() {
    }

    public Deck(List<? extends ExperimentCard> cards) {
        if (cards == null) {
            throw new IllegalArgumentException("Card collection cannot be null!");
        }
        for (ExperimentCard card : cards) {
            if (card == null) {
                throw new IllegalArgumentException("Card collection cannot contain null!");
            }
        }
        this.cards.addAll(cards);
    }

    public ExperimentCard draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Deck is empty. Cannot draw a card!");
        }

        int lastIndex = cards.size() - 1;
        ExperimentCard drawnCard = cards.remove(lastIndex);

        assert cards.size() == lastIndex : "Internal error: Failed to decrement card count in deck!";

        return drawnCard;
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public void addToDeck(ExperimentCard card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null!");
        }
        cards.add(card);
    }

    public void addAll(List<? extends ExperimentCard> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("Card collection cannot be null!");
        }
        for (ExperimentCard card : newCards) {
            if (card == null) {
                throw new IllegalArgumentException("Card collection cannot contain null!");
            }
        }
        cards.addAll(newCards);
    }

    public List<ExperimentCard> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int remainingCards() {
        return cards.size();
    }
}