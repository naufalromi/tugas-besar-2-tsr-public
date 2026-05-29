package catan.service;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.Deck;

public class CardService {
    public ExperimentCard drawCard(Deck deck, Player player){
        ExperimentCard card = deck.draw();
        player.addCards(card);
        return card;
    }
    public void playCard(GameState state, int cardIndex){
        Player player=state.getCurrentPlayer();
        player.getCards().get(cardIndex).applyEffect(state, player);
    }
}
