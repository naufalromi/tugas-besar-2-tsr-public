package catan.model.card;

import catan.api.ExperimentCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<ExperimentCard> cards = new ArrayList<>();

    public ExperimentCard draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Deck sudah kosong, tidak bisa mengambil kartu!");
        }

        int lastIndex = cards.size() - 1;
        ExperimentCard drawnCard = cards.remove(lastIndex);

        assert cards.size() == lastIndex : "Internal Error: Gagal mengurangi jumlah kartu dari tumpukan!";

        return drawnCard;
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public void addToDeck(ExperimentCard card) {
        if (card == null) {
            throw new IllegalArgumentException("Kartu yang dimasukkan tidak boleh null!");
        }
        cards.add(card);
    }

    public void addAll(List<? extends ExperimentCard> newCards) {
        if (newCards == null) {
            throw new IllegalArgumentException("Kumpulan kartu tidak boleh null!");
        }
        cards.addAll(newCards);
    }

    public int remainingCards() {
        return cards.size();
    }
}