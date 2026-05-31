package catan.service;

import java.util.List;

import catan.api.GameState;
import catan.api.Player;
import catan.exceptions.MoneyNotInsufficient;
import catan.model.asset.Laboratorium;
import catan.model.asset.Pipa;
import catan.model.asset.PosPantau;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.HarborTradeRule;
import catan.model.value.ResourceType;
import catan.model.value.TurnPhase;

public class BuildService {
    private final GameState state;
    public BuildService(GameState state){
        this.state=state; 
    }
    private boolean isEdgeConnected(Edge edge,Player player){
        boolean connectedNode1= (edge.getEndNode().hasBuilding() && edge.getEndNode().getBuilding().getOwner()==player);
        boolean connectedNode2= (edge.getEndNode().hasBuilding() && edge.getStartNode().getBuilding().getOwner()==player);
        boolean connectedEdge2= false;
        boolean connectedEdge1= false;
        for (Edge e : edge.getEndNode().getAdjacentEdges()) {
            if (e!=edge && e.hasPipe() && e.getPipe().getOwner()==player) {
                connectedEdge1=true;
                break;
            }
        }
        for (Edge e : edge.getStartNode().getAdjacentEdges()) {
            if (e!=edge && e.hasPipe() && e.getPipe().getOwner()==player) {
                connectedEdge2=true;
                break;
            }
        }
        return connectedNode1 || connectedNode2 || connectedEdge2 || connectedEdge1;
    }
    private boolean isNodeConnected(Node node,Player player){
        for (Edge e : node.getAdjacentEdges()) {
            if (e.hasPipe() && e.getPipe().getOwner()==player) {
                return true;
            }
        }
        return false;
    }

    public Pipa buildPipe(Edge edge){
        Player player=state.getCurrentPlayer();
        if (!isEdgeConnected(edge, player)) {
            throw new IllegalArgumentException("Edge need to be connected");
        }
        if (state.getTurnPhase()!=TurnPhase.INITIAL_SETUP && state.getTurnPhase()!=TurnPhase.ROAD_BUILDING) {
            if (player.getResourceCount(ResourceType.KAYU)<1 || player.getResourceCount(ResourceType.BATUBATA)<1) {
                throw new MoneyNotInsufficient("Not enough resources to build pipe.");
            }
            player.removeResource(ResourceType.KAYU,1);
            player.removeResource(ResourceType.BATUBATA,1);
            state.getBank().depositResource(ResourceType.KAYU, 1);
            state.getBank().depositResource(ResourceType.BATUBATA, 1);
        }
        
        
        Pipa pipe= new Pipa(player, edge);
        edge.placePipe(pipe);
        player.addPipe();
        if (state.getTurnPhase()==TurnPhase.ROAD_BUILDING) {
            state.setTurnPhase(TurnPhase.MAIN_PHASE);
        }
        return pipe;
    }
    public boolean canBuildOnNode(Node node){
        if (!node.hasBuilding()) {
            return true;
        }
       return node.getBuilding().getOwner()==state.getCurrentPlayer();
    }
    public boolean canBuildOnEdge(Edge edge){
       return !edge.hasPipe();
    }
    public PosPantau buildWatchPost(Node node){
        Player player=state.getCurrentPlayer();
        if (state.getTurnPhase()!=TurnPhase.INITIAL_SETUP) {
            if (player.getResourceCount(ResourceType.KAYU)<1 || player.getResourceCount(ResourceType.BATUBATA)<1 || player.getResourceCount(ResourceType.BANANA)<1 || player.getResourceCount(ResourceType.GANDUM)<1) {
                throw new MoneyNotInsufficient("Not enough resources to build Watch Tower.");
            }
            if (!isNodeConnected(node, player)) {
                throw new IllegalArgumentException("Node need to be connected");
            }
            player.removeResource(ResourceType.KAYU,1);
            player.removeResource(ResourceType.BATUBATA,1);
            player.removeResource(ResourceType.BANANA,1);
            player.removeResource(ResourceType.GANDUM,1);

            state.getBank().depositResource(ResourceType.KAYU, 1);
            state.getBank().depositResource(ResourceType.BATUBATA, 1);
            state.getBank().depositResource(ResourceType.BANANA, 1);
            state.getBank().depositResource(ResourceType.GANDUM, 1);

        }
        PosPantau building= new PosPantau(player, node);
        node.placeBuilding(building);
        player.addAsset(building);
        for (Tile tile : node.getAdjacentTiles()) {
            if (tile.isHarbor()) {
                player.addHarborTradeRule(new HarborTradeRule(tile.getHarborResource(), tile.getHarborRatio()));
            }
        }
        return building;
    }
    public Laboratorium upgradeToLaboratory(Node node){
        Player player=state.getCurrentPlayer();
        if (node.getBuilding().getOwner()!=player) {
            throw new IllegalArgumentException("this node has someone else's watch tower");
        }
        if (!node.hasBuilding()){
            throw new IllegalArgumentException("node ini Belum ada pos pantau");
        }
        if (!(node.getBuilding() instanceof PosPantau)) {
            throw new IllegalArgumentException("cant be upgraded again");
        }
        if (player.getResourceCount(ResourceType.BIJIH)<3 || player.getResourceCount(ResourceType.GANDUM)<2) {
            throw new MoneyNotInsufficient("Not enough resources to build Lab.");
        }
        player.removeResource(ResourceType.BIJIH,3);
        player.removeResource(ResourceType.GANDUM,2);
        state.getBank().depositResource(ResourceType.BIJIH, 3);
        state.getBank().depositResource(ResourceType.GANDUM, 2);
        Laboratorium building=new Laboratorium(player,node);
        node.placeBuilding(building);
        return building;
    }
}
