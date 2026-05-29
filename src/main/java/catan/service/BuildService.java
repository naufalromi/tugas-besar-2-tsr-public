package catan.service;

import catan.api.GameState;
import catan.api.Player;
import catan.model.asset.Laboratorium;
import catan.model.asset.Pipa;
import catan.model.asset.PosPantau;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.value.ResourceType;

public class BuildService {
    private final GameState state;
    public BuildService(GameState state ){
        this.state=state; 
    }
    public Pipa buildPipe(Edge edge){
        Player player=state.getCurrentPlayer();
        if (player.getResourceCount(ResourceType.KAYU)<1 || player.getResourceCount(ResourceType.BATUBATA)<1) {
             //throw error
        }
        Pipa pipe= new Pipa(player, edge);
        edge.placePipe(pipe);
        player.addPipe();
        return pipe;
    }
    public PosPantau buildWatchPost(Node node){
        Player player=state.getCurrentPlayer();
        if (player.getResourceCount(ResourceType.KAYU)<1 || player.getResourceCount(ResourceType.BATUBATA)<1 || player.getResourceCount(ResourceType.BANANA)<1 || player.getResourceCount(ResourceType.GANDUM)<1) {
             //throw error
        }
        PosPantau building= new PosPantau(player, node);
        node.placeBuilding(building);
        player.addVictoryPoint();
        return building;
    }
    public Laboratorium upgradeToLaboratory(Node node){
        Player player=state.getCurrentPlayer();
        if (player.getResourceCount(ResourceType.KAYU)<1 || player.getResourceCount(ResourceType.BATUBATA)<1 || player.getResourceCount(ResourceType.BANANA)<1 || player.getResourceCount(ResourceType.GANDUM)<1) {
             //throw error
        }
        if (node.getBuilding().getOwner()!=player) {
            //throw error
        }
        if (!node.hasBuilding()){
            //throw error
        }
        if (!(node.getBuilding() instanceof PosPantau)) {
            //throw error
        }
        Laboratorium building=new Laboratorium(player,node);
        node.placeBuilding(building);
        return building;
    }
}
