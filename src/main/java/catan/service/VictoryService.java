package catan.service;

import java.util.List;

import catan.api.Player;


public class VictoryService {
    private final List<Player> players;
    public VictoryService(List<Player> players){
        this.players=players;
    }
    int calculateVictoryPoints(Player player){
        return player.getVictoryPoint();
    }
    Player findWinner(){
        Player winner=null;
        int biggest=0;
        for (Player player : players) {
            if (biggest<=calculateVictoryPoints(player)){
                biggest=calculateVictoryPoints(player);
                winner=player;
            }
        }
        return winner;
    }
}
