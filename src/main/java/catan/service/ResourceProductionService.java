package catan.service;

import java.util.List;

import catan.api.Bank;
import catan.api.Player;
import catan.model.graph.Board;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.DiceRoll;

public class ResourceProductionService {
    private final Board board;
    private final Bank bank;
    private final List<Player> players;
    public ResourceProductionService(Board board,Bank bank,List<Player> players){
        this.bank=bank;
        this.board=board;
        this.players=players;
    }
    public void distributeResources(DiceRoll roll){
        List<Tile> tiles=board.getTilesByDiceNumber(roll.getTotal());
        for (Tile tile : tiles) {
            distributeFromTile(tile);
        }    
    }
    public void distributeFromTile(Tile tile){
        for (Player player: players) {
            for (Node node : tile.getCornerNodes()){
                if (node.hasBuilding() && node.getBuilding().getOwner()==player) {
                    bank.takeResource(tile.getType().getResourceType(), 1);
                    player.addResource(tile.getType().getResourceType(), 1);
                }
            }    
        }
    }
}
