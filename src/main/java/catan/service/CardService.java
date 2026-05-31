package catan.service;


import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.Deck;

public class CardService {
    private final Deck deck;
    public CardService(Deck deck) {
        if (deck == null) {
            throw new IllegalArgumentException("Deck cannot be null!");
        }
        this.deck = deck;
    }

    public ExperimentCard drawCard(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null!");
        }

        ExperimentCard card = deck.draw();
        player.addCards(card);
        return card;
    }

    public void playCard(GameState state, int cardIndex) {
        if (state == null) {
            throw new IllegalArgumentException("GameState cannot be null!");
        }

        Player player = state.getCurrentPlayer();
        if (player == null) {
            throw new IllegalStateException("No current player is available!");
        }
        if (cardIndex < 0 || cardIndex >= player.getCards().size()) {
            throw new IllegalArgumentException("Card index is invalid!");
        }

        ExperimentCard card = player.getCards().get(cardIndex);
        card.applyEffect(state, player);
        player.TakeCard(cardIndex);
        deck.addToDeck(card);
        deck.shuffle();
    }
}
