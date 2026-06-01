package catan.service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import catan.api.Bank;
import catan.api.Player;
import catan.model.asset.Laboratorium;
import catan.model.graph.Board;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.DiceRoll;
import catan.model.value.ResourceType;

public class ResourceProductionService {
    private final Board board;
    private final BankService bankService;
    private final List<Player> players;
    public ResourceProductionService(Board board,Bank bank,List<Player> players){
        this(board, new BankService(bank), players);
    }
    public ResourceProductionService(Board board,BankService bankService,List<Player> players){
        if (bankService == null) {
            throw new IllegalArgumentException("Bank service cannot be null.");
        }
        this.bankService=bankService;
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
                    int amount=1;
                    if (node.getBuilding() instanceof Laboratorium) {
                        amount=2;
                    }
                    bankService.receiveResource(player, tile.getType().getResourceType(),amount);
                }
            }    
        }
    }

    public Map<ResourceType, Integer> distributeInitialResources(Player player, Node node) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null.");
        }

        Map<ResourceType, Integer> receivedResources = new EnumMap<>(ResourceType.class);
        for (Tile tile : node.getAdjacentTiles()) {
            ResourceType resourceType = tile.getType().getResourceType();
            if (resourceType == null) {
                continue;
            }

            bankService.receiveResource(player, resourceType);
            receivedResources.merge(resourceType, 1, Integer::sum);
        }
        return receivedResources;
    }
}
