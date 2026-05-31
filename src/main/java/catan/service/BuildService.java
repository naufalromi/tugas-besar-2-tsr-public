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
    private final BankService bankService;
    public BuildService(GameState state){
        this.state=state;
        this.bankService = new BankService(state.getBank());
    }
    private boolean isEdgeConnected(Edge edge, Player player) {
        boolean connectedToNode1 = (edge.getEndNode().hasBuilding() && edge.getEndNode().getBuilding().getOwner() == player);
        boolean connectedToNode2 = (edge.getStartNode().hasBuilding() && edge.getStartNode().getBuilding().getOwner() == player);

        if (connectedToNode1 || connectedToNode2) {
            return true;
        }

        boolean connectedEdge1 = false;
        if (!edge.getEndNode().hasBuilding() || edge.getEndNode().getBuilding().getOwner() == player) {
            for (Edge e : edge.getEndNode().getAdjacentEdges()) {
                if (e != edge && e.hasPipe() && e.getPipe().getOwner() == player) {
                    connectedEdge1 = true;
                    break;
                }
            }
        }

        boolean connectedEdge2 = false;
        if (!edge.getStartNode().hasBuilding() || edge.getStartNode().getBuilding().getOwner() == player) {
            for (Edge e : edge.getStartNode().getAdjacentEdges()) {
                if (e != edge && e.hasPipe() && e.getPipe().getOwner() == player) {
                    connectedEdge2 = true;
                    break;
                }
            }
        }

        return connectedEdge1 || connectedEdge2;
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
        Player player = state.getCurrentPlayer();

        if (!canBuildOnEdge(edge)) {
            throw new IllegalArgumentException("Edge is already occupied by another pipe.");
        }

        if (!isEdgeConnected(edge, player)) {
            throw new IllegalArgumentException("Edge needs to be connected to your own pipe or building.");
        }

        if (state.getTurnPhase() != TurnPhase.INITIAL_SETUP && state.getTurnPhase() != TurnPhase.ROAD_BUILDING) {
            if (player.getResourceCount(ResourceType.KAYU) < 1 || player.getResourceCount(ResourceType.BATUBATA) < 1) {
                throw new MoneyNotInsufficient("Not enough resources to build pipe.");
            }
            bankService.discardResource(player, ResourceType.KAYU);
            bankService.discardResource(player, ResourceType.BATUBATA);
        }

        Pipa pipe = new Pipa(player, edge);
        edge.placePipe(pipe);
        player.addAsset(pipe);
        return pipe;
    }
    public boolean canBuildOnNode(Node node){
        if (node.hasBuilding()) {
            return node.getBuilding().getOwner() == state.getCurrentPlayer();
        }
        for (Edge e : node.getAdjacentEdges()) {
            Node adjacentNode = (e.getStartNode() == node) ? e.getEndNode() : e.getStartNode();
            if (adjacentNode.hasBuilding()) {
                return false;
            }
        }
        return true;
    }
    public boolean canBuildOnEdge(Edge edge){
       return !edge.hasPipe();
    }
    public PosPantau buildWatchPost(Node node){
        Player player = state.getCurrentPlayer();
        if (!canBuildOnNode(node) || node.hasBuilding()) {
            throw new IllegalArgumentException("Cannot build here. Violates distance rule or node is already occupied.");
        }

        if (state.getTurnPhase() != TurnPhase.INITIAL_SETUP) {
            if (player.getResourceCount(ResourceType.KAYU) < 1 ||
                    player.getResourceCount(ResourceType.BATUBATA) < 1 ||
                    player.getResourceCount(ResourceType.BANANA) < 1 ||
                    player.getResourceCount(ResourceType.GANDUM) < 1) {
                throw new MoneyNotInsufficient("Not enough resources to build Watch Tower.");
            }
            if (!isNodeConnected(node, player)) {
                throw new IllegalArgumentException("Node needs to be connected to your existing pipe network.");
            }
            bankService.discardResource(player, ResourceType.KAYU);
            bankService.discardResource(player, ResourceType.BATUBATA);
            bankService.discardResource(player, ResourceType.BANANA);
            bankService.discardResource(player, ResourceType.GANDUM);
        }

        PosPantau building = new PosPantau(player, node);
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
        Player player = state.getCurrentPlayer();

        if (!node.hasBuilding()){
            throw new IllegalArgumentException("There's no Watch Post in this node to upgrade!");
        }
        if (node.getBuilding().getOwner() != player) {
            throw new IllegalArgumentException("This node has someone else's Watch Post.");
        }
        if (!(node.getBuilding() instanceof PosPantau)) {
            throw new IllegalArgumentException("This building cannot be upgraded again (Already a Laboratory).");
        }

        if (player.getResourceCount(ResourceType.BIJIH) < 3 || player.getResourceCount(ResourceType.GANDUM) < 2) {
            throw new MoneyNotInsufficient("Not enough resources to build Lab.");
        }

        bankService.discardResource(player, ResourceType.BIJIH, 3);
        bankService.discardResource(player, ResourceType.GANDUM, 2);

        PosPantau oldBuilding = (PosPantau) node.getBuilding();
        node.removeBuilding();

        player.removeAsset(oldBuilding);

        Laboratorium building = new Laboratorium(player, node);
        node.placeBuilding(building);

        player.addAsset(building);
        return building;
    }
}
