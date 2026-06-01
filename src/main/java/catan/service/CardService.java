package catan.service;


import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.Deck;
import catan.model.card.KnightCard;
import catan.model.value.ResourceType;

public class CardService {
    private final Deck deck;
    private final GameState state;
    private  BankService bankService;
    public CardService(Deck deck, GameState state) {
        if (deck == null) {
            throw new IllegalArgumentException("Deck cannot be null!");
        }

        this.deck = deck;
        this.state=state;
        this.bankService=new BankService(state.getBank());
    }

    public ExperimentCard drawCard(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null!");
        }

        ExperimentCard card = deck.draw();
        player.addCards(card);
        bankService.discardResource(player, ResourceType.GANDUM, 1);
        bankService.discardResource(player, ResourceType.BIJIH, 1);
        bankService.discardResource(player, ResourceType.BANANA, 1);
        return card;
    }

    public void playCard(int cardIndex) {
        Player player = state.getCurrentPlayer();
        if (player == null) {
            throw new IllegalStateException("No current player is available!");
        }
        playCard(player, cardIndex);
    }

    public void playCard(Player player, int cardIndex) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null!");
        }
        if (cardIndex < 0 || cardIndex >= player.getCards().size()) {
            throw new IllegalArgumentException("Card index is invalid!");
        }

        ExperimentCard card = player.getCards().get(cardIndex);
        card.applyEffect(state, player);
        player.takeCard(cardIndex);
        if (card instanceof KnightCard) {
            player.addPlayedCard(card);
            return;
        }
        deck.addToDeck(card);
        deck.shuffle();
    }
}
