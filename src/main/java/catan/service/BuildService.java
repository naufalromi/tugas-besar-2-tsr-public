package catan.service;

import java.util.HashSet;
import java.util.Set;

import catan.api.GameState;
import catan.api.Player;
import catan.exceptions.MoneyNotInsufficient;
import catan.exceptions.NoMoreAssetException;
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
    private static final int MIN_LONGEST_ROAD_LENGTH = 5;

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
        if (player.getPipesCount()>15) {
            throw new NoMoreAssetException("pipa anda sudah ada 15, ga boleh nambah lagi");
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
        updateLongestRoadHolder();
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
        if (player.posPantauCount()>5) {
            throw new NoMoreAssetException("Pos pantau anda sudah ada lima, ga boleh nambah lagi");
        }
        Player previousLongestRoadHolder = state.getLongestRoadHolder();
        int previousLongestRoadLength = previousLongestRoadHolder == null
                ? 0
                : calculateLongestRoad(previousLongestRoadHolder);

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
        boolean previousHolderWasCut = previousLongestRoadHolder != null
                && previousLongestRoadHolder != player
                && calculateLongestRoad(previousLongestRoadHolder) < previousLongestRoadLength;
        updateLongestRoadHolder(previousHolderWasCut);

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
        if (player.LabCount()>4) {
            throw new NoMoreAssetException("Lab anda sudah ada 4");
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

    public void updateLongestRoadHolder() {
        updateLongestRoadHolder(false);
    }

    private void updateLongestRoadHolder(boolean previousHolderWasCut) {
        Player currentHolder = state.getLongestRoadHolder();
        Player bestPlayer = null;
        int bestScore = 0;
        int currentHolderScore = 0;
        boolean bestScoreTied = false;

        for (Player player : state.getAllPlayers()) {
            int score = calculateLongestRoad(player);
            if (player.equals(currentHolder)) {
                currentHolderScore = score;
            }
            if (score > bestScore) {
                bestPlayer = player;
                bestScore = score;
                bestScoreTied = false;
            } else if (score == bestScore && score > 0) {
                bestScoreTied = true;
            }
        }

        if (previousHolderWasCut && bestScoreTied) {
            state.setLongestRoadHolder(null);
        } else if (currentHolder != null && currentHolderScore >= MIN_LONGEST_ROAD_LENGTH && currentHolderScore == bestScore) {
            state.setLongestRoadHolder(currentHolder);
        } else if (bestScore >= MIN_LONGEST_ROAD_LENGTH && !bestScoreTied) {
            state.setLongestRoadHolder(bestPlayer);
        } else {
            state.setLongestRoadHolder(null);
        }
    }

    public int calculateLongestRoad(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }

        int longestRoad = 0;
        for (Edge edge : state.getBoard().getEdges()) {
            if (!isPlayerPipe(edge, player)) {
                continue;
            }

            Set<Edge> usedEdges = new HashSet<>();
            usedEdges.add(edge);
            longestRoad = Math.max(longestRoad, 1 + calculateLongestRoadFrom(edge.getStartNode(), player, usedEdges));

            usedEdges = new HashSet<>();
            usedEdges.add(edge);
            longestRoad = Math.max(longestRoad, 1 + calculateLongestRoadFrom(edge.getEndNode(), player, usedEdges));
        }
        return longestRoad;
    }

    private int calculateLongestRoadFrom(Node node, Player player, Set<Edge> usedEdges) {
        if (isBlockedByOpponentBuilding(node, player)) {
            return 0;
        }

        int longestRoad = 0;
        for (Edge edge : node.getAdjacentEdges()) {
            if (usedEdges.contains(edge) || !isPlayerPipe(edge, player)) {
                continue;
            }

            usedEdges.add(edge);
            longestRoad = Math.max(
                    longestRoad,
                    1 + calculateLongestRoadFrom(edge.getOppositeNode(node), player, usedEdges)
            );
            usedEdges.remove(edge);
        }
        return longestRoad;
    }

    private boolean isPlayerPipe(Edge edge, Player player) {
        return edge.hasPipe() && edge.getPipe().getOwner() == player;
    }

    private boolean isBlockedByOpponentBuilding(Node node, Player player) {
        return node.hasBuilding() && node.getBuilding().getOwner() != player;
    }

}
