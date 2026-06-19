package catan.service;

import java.util.List;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.VictoryPointCard;


public class VictoryService {
    private final CardService cardService;
    public VictoryService(CardService cardService){
        this.cardService=cardService;
    }
    public int calculateRealVictoryPoints(Player player){
        int total = player.getVictoryPoint();
        // for (ExperimentCard card : player.getCards()) {
        //     if (card instanceof VictoryPointCard) {
        //         total++;
        //     }
        // }
        return total;
    }
    public boolean VPSufficientToWin(Player player){
        return calculateRealVictoryPoints(player)>=10;
    }

    private void applyVictoryPointCards(Player player) {
        List<ExperimentCard> cards = player.getCards();
        for (int i = cards.size() - 1; i >= 0; i--) {
            if (cards.get(i) instanceof VictoryPointCard) {
                cardService.playCard(player, i);
            }
        }
    }

    public Player findWinner(GameState state){
        Player winner=null;
        int biggest=0;
        for (Player player : state.getAllPlayers()) {
            calculateRealVictoryPoints(player);
            int vp = player.getVictoryPoint();
            if (vp > biggest){
                biggest = vp;
                winner = player;
            }
        }
        return winner;
    }
}
