package catan.model.card;

import catan.api.ExperimentCard;

import java.util.ArrayDeque;
import java.util.Deque;

public class Deck {
    private final Deque<ExperimentCard> cards = new ArrayDeque<>();

    public ExperimentCard draw() {
        // Belum diimplementasikan.
        return null;
    }

    public void shuffle() {
        // Belum diimplementasikan.
    }
    
    public void addToDeck(ExperimentCard card) {
        // Belum diimplementasikan.
    }

    public int remainingCards() {
        // Belum diimplementasikan.
        return 0;
    }
}
