package catan.plugin_example.bot;

import catan.api.Action;
import catan.api.Bot;
import catan.api.GameState;
import catan.model.action.BuildPipeAction;
import catan.model.action.BuildWatchPostAction;
import catan.model.action.BuyCardAction;
import catan.model.action.EndInitialSetupAction;
import catan.model.action.EndTurnAction;
import catan.model.action.MoveRobberAction;
import catan.model.action.RollDiceAction;
import catan.model.action.UpgradeToLaboratoryAction;
import catan.model.asset.PosPantau;
import catan.model.action.BankTradeAction;
import catan.model.value.TradeOffer;
import java.util.Map;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.state.PlayerImpl;
import catan.model.value.ResourceType;
import catan.model.value.TerrainType;
import catan.model.value.TurnPhase;
import catan.model.value.HarborTradeRule;
import catan.model.action.PlayGenericCardAction;
import catan.api.ExperimentCard;
import catan.model.card.KnightCard;
import catan.model.card.MonopolyCard;
import catan.model.card.RoadBuildingCard;
import java.util.HashSet;
import java.util.Set;

public class CityRushBot extends PlayerImpl implements Bot {

    private boolean builtWPThisSetupTurn = false;
    private boolean builtPipeThisSetupTurn = false;
    
    private int lastBuiltSetupNodeId = -1;
    private String lastActionIntent = "";
    private int repeatCount = 0;

    public CityRushBot(String name, String color) {
        super(name, color);
    }

    @Override
    public Action takeTurn(GameState state) {
        TurnPhase phase = state.getTurnPhase();
        if (phase == TurnPhase.INITIAL_SETUP) return handleInitialSetup(state);
        if (phase == TurnPhase.WAITING_FOR_DICE) return wrapAction(new RollDiceAction(), "ROLL_DICE", phase);
        if (phase == TurnPhase.MAIN_PHASE) return handleMainPhase(state);
        if (phase == TurnPhase.MOVING_ROBBER) return handleMovingRobber(state);
        
        return wrapAction(new EndTurnAction(), "END_DEFAULT", phase);
    }

    private Action wrapAction(Action action, String intent, TurnPhase phase) {
        if (intent.equals(lastActionIntent) && !intent.startsWith("END_")) {
            repeatCount++;
            if (repeatCount >= 2) {
                System.out.println("LOG: Bot " + getName() + " gagal mengeksekusi " + intent + ". Memaksa End Turn.");
                repeatCount = 0;
                lastActionIntent = "END_FORCED";
                if (phase == TurnPhase.INITIAL_SETUP) return new EndInitialSetupAction();
                return new EndTurnAction();
            }
        } else {
            repeatCount = 0;
            lastActionIntent = intent;
        }
        return action;
    }

    private Action handleMainPhase(GameState state) {
        if (canUpgradeCity(state)) {
            int watchPostId = findBestWatchPostToUpgrade(state);
            if (watchPostId != -1) return wrapAction(new UpgradeToLaboratoryAction(watchPostId), "CITY_" + watchPostId, state.getTurnPhase());
        }
        if (canBuildWatchPost(state)) {
            int nodeId = findBestNodeForWatchPost(state);
            if (nodeId != -1) return wrapAction(new BuildWatchPostAction(nodeId), "WP_" + nodeId, state.getTurnPhase());
        }
        if (canBuildPipe(state)) {
            int edgeId = findBestEdgeForPipe(state);
            if (edgeId != -1) return wrapAction(new BuildPipeAction(edgeId), "PIPE_" + edgeId, state.getTurnPhase());
        }
        if (canBuyDevelopmentCard()) {
            return wrapAction(new BuyCardAction(), "BUY_CARD", state.getTurnPhase());
        }

        // Mainkan kartu
        int cardIdx = findPlayableCardIndex();
        if (cardIdx != -1) {
            return wrapAction(new PlayGenericCardAction(cardIdx), "PLAY_CARD_" + cardIdx, state.getTurnPhase());
        }

        Action tradeAction = attemptBankTrade(state);
        if (tradeAction != null) {
            return wrapAction(tradeAction, "BANK_TRADE", state.getTurnPhase());
        }

        return wrapAction(new EndTurnAction(), "END_MAIN", state.getTurnPhase());
    }

    private int findPlayableCardIndex() {
        for (int i = 0; i < getCards().size(); i++) {
            ExperimentCard card = getCards().get(i);
            if (card instanceof KnightCard || card instanceof MonopolyCard || card instanceof RoadBuildingCard) {
                return i;
            }
        }
        return -1;
    }

    private Action attemptBankTrade(GameState state) {
        ResourceType neededResource = getMostNeededResource();
        if (neededResource == null) return null;

        for (ResourceType ownedType : ResourceType.values()) {
            if (ownedType == neededResource) continue;

            int bestRatio = getBestTradeRatio(ownedType);

            if (getResourceCount(ownedType) >= bestRatio) {
                if (state.getBank().hasResource(neededResource, 1)) {
                    return new BankTradeAction(new TradeOffer(
                            this, 
                            null, 
                            Map.of(ownedType, bestRatio), 
                            Map.of(neededResource, 1)
                    ));
                }
            }
        }
        return null;
    }

    private int getBestTradeRatio(ResourceType type) {
        int ratio = 4; 
        for (HarborTradeRule rule : getHarborTradeRules()) {
            if (rule.appliableTo(type)) {
                ratio = Math.min(ratio, rule.getRatio());
            }
        }
        return ratio;
    }

    private ResourceType getMostNeededResource() {
        // City Rush memprioritaskan Bijih dan Gandum terlebih dahulu
        if (getResourceCount(ResourceType.BIJIH) == 0) return ResourceType.BIJIH;
        if (getResourceCount(ResourceType.GANDUM) == 0) return ResourceType.GANDUM;
        if (getResourceCount(ResourceType.BATUBATA) == 0) return ResourceType.BATUBATA;
        if (getResourceCount(ResourceType.KAYU) == 0) return ResourceType.KAYU;
        if (getResourceCount(ResourceType.BANANA) == 0) return ResourceType.BANANA;
        return null;
    }

    private Action handleInitialSetup(GameState state) {
        if (!builtWPThisSetupTurn) {
            int bestNodeId = findBestInitialSetupNode(state);
            if (bestNodeId != -1) {
                builtWPThisSetupTurn = true;
                lastBuiltSetupNodeId = bestNodeId; 
                return wrapAction(new BuildWatchPostAction(bestNodeId), "SETUP_WP_" + bestNodeId, state.getTurnPhase());
            }
        } else if (!builtPipeThisSetupTurn) {
            int bestEdgeId = findBestInitialSetupEdge(state);
            if (bestEdgeId != -1) {
                builtPipeThisSetupTurn = true;
                return wrapAction(new BuildPipeAction(bestEdgeId), "SETUP_PIPE_" + bestEdgeId, state.getTurnPhase());
            }
        }
        
        builtWPThisSetupTurn = false;
        builtPipeThisSetupTurn = false;
        lastBuiltSetupNodeId = -1;
        return wrapAction(new EndInitialSetupAction(), "END_SETUP", state.getTurnPhase());
    }

    private Action handleMovingRobber(GameState state) {
        Tile currentRobberTile = state.getBoard().getRobberTile();
        Tile bestTile = null;
        int bestScore = -1;

        for (Tile tile : state.getBoard().getTiles()) {
            if (tile == currentRobberTile || tile.getType() == TerrainType.GURUN || tile.getType() == TerrainType.LAUT) continue;
            if (hasTileTouching(tile, this)) continue;

            int score = getTileRobberScore(tile);
            if (score > bestScore) {
                bestScore = score;
                bestTile = tile;
            }
        }
        if (bestTile != null) {
            int index = state.getBoard().getTiles().indexOf(bestTile);
            return wrapAction(new MoveRobberAction(index, null), "ROBBER_" + index, state.getTurnPhase());
        }
        return wrapAction(new EndTurnAction(), "END_ROBBER", state.getTurnPhase());
    }

    // ============ ASSET COUNTING & RESOURCE CHECKING ============

    private int countPipes(GameState state) {
        int count = 0;
        for (Edge edge : state.getBoard().getEdges()) {
            if (edge.hasPipe() && edge.getPipe().getOwner() == this) count++;
        }
        return count;
    }

    private int countWatchPosts(GameState state) {
        int count = 0;
        for (Node node : state.getBoard().getNodes()) {
            if (node.hasBuilding() && node.getBuilding().getOwner() == this && node.getBuilding() instanceof PosPantau) count++;
        }
        return count;
    }

    private int countCities(GameState state) {
        int count = 0;
        for (Node node : state.getBoard().getNodes()) {
            if (node.hasBuilding() && node.getBuilding().getOwner() == this && !(node.getBuilding() instanceof PosPantau)) count++;
        }
        return count;
    }

    private boolean canUpgradeCity(GameState state) {
        return countCities(state) < 4 && 
               getResourceCount(ResourceType.BIJIH) >= 3 && getResourceCount(ResourceType.GANDUM) >= 2;
    }

    private boolean canBuildWatchPost(GameState state) {
        return countWatchPosts(state) < 5 && 
               getResourceCount(ResourceType.KAYU) >= 1 && getResourceCount(ResourceType.BATUBATA) >= 1 &&
               getResourceCount(ResourceType.GANDUM) >= 1 && getResourceCount(ResourceType.BANANA) >= 1;
    }

    private boolean canBuildPipe(GameState state) {
        return countPipes(state) < 15 && 
               getResourceCount(ResourceType.KAYU) >= 1 && getResourceCount(ResourceType.BATUBATA) >= 1;
    }

    private boolean canBuyDevelopmentCard() {
        return getResourceCount(ResourceType.BIJIH) >= 1 && getResourceCount(ResourceType.GANDUM) >= 1 &&
               getResourceCount(ResourceType.BANANA) >= 1;
    }

    // ============ NODE SCORING (CITY RUSH FOCUSED) ============

    private double scoreNodeForExpansion(Node node) {
        double score = 0.0;
        int productiveTiles = 0;
        int targetResourceTiles = 0;
        double probabilitySum = 0.0;

        for (Tile tile : node.getAdjacentTiles()) {
            if (tile.getType() == TerrainType.LAUT || tile.getType() == TerrainType.GURUN) continue;
            
            productiveTiles++;
            // TARGET CITY RUSH: BIJIH (GUNUNG) & GANDUM (LADANG)
            if (tile.getType() == TerrainType.GUNUNG || tile.getType() == TerrainType.LADANG) {
                targetResourceTiles++;
            }
            probabilitySum += getProbabilityWeight(tile.getNumber());
        }

        score += productiveTiles * 10000.0;
        score += targetResourceTiles * 1000.0;
        
        if (productiveTiles > 0 && productiveTiles == targetResourceTiles) {
            score += 5000.0;
        }
        score += probabilitySum;
        return score;
    }

    private double getProbabilityWeight(int tokenValue) {
        return switch (tokenValue) {
            case 6, 8 -> 5.0;
            case 5, 9 -> 4.0;
            case 4, 10 -> 3.0;
            case 3, 11 -> 2.0;
            case 2, 12 -> 1.0;
            default -> 0.0;
        };
    }

    private int getTileRobberScore(Tile tile) {
        int tokenValue = tile.getNumber();
        return switch (tokenValue) {
            case 6, 8 -> 100;
            case 5, 9 -> 80;
            case 4, 10 -> 60;
            case 3, 11 -> 40;
            default -> 20;
        };
    }

    private int findBestInitialSetupNode(GameState state) {
        int bestNodeId = -1;
        double bestScore = -1.0; 

        for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
            Node node = state.getBoard().getNodes().get(i);
            if (isLegalNodePlacement(node)) {
                double score = scoreNodeForExpansion(node);
                if (score > bestScore) {
                    bestScore = score;
                    bestNodeId = i;
                }
            }
        }
        return bestNodeId;
    }

    private int findBestNodeForWatchPost(GameState state) {
        int bestNodeId = -1;
        double bestScore = -1.0;

        for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
            Node node = state.getBoard().getNodes().get(i);
            if (isLegalMainPhaseWatchPostPlacement(node)) {
                double score = scoreNodeForExpansion(node);
                if (score > bestScore) {
                    bestScore = score;
                    bestNodeId = i;
                }
            }
        }
        return bestNodeId;
    }

    private int findBestWatchPostToUpgrade(GameState state) {
        for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
            Node node = state.getBoard().getNodes().get(i);
            if (node.hasBuilding() && node.getBuilding() instanceof PosPantau && 
                node.getBuilding().getOwner() == this) {
                return i;
            }
        }
        return -1;
    }

    private int findBestInitialSetupEdge(GameState state) {
        int bestEdgeId = -1;
        double bestScore = -1.0;

        for (int i = 0; i < state.getBoard().getEdges().size(); i++) {
            Edge edge = state.getBoard().getEdges().get(i);
            if (isLegalSetupEdgePlacement(edge, state)) {
                Node targetNode = getUnconnectedEndNode(edge);
                if (targetNode != null && !targetNode.hasBuilding()) {
                    double score = scoreNodeForExpansion(targetNode);
                    if (score > bestScore) {
                        bestScore = score;
                        bestEdgeId = i;
                    }
                }
            }
        }
        
        if (bestEdgeId == -1) {
            for (int i = 0; i < state.getBoard().getEdges().size(); i++) {
                if (isLegalSetupEdgePlacement(state.getBoard().getEdges().get(i), state)) return i;
            }
        }
        return bestEdgeId;
    }

    private int findBestEdgeForPipe(GameState state) {
        int bestEdgeId = -1;
        double bestScore = -1.0;

        for (int i = 0; i < state.getBoard().getEdges().size(); i++) {
            Edge edge = state.getBoard().getEdges().get(i);
            if (!isLegalMainPhaseEdgePlacement(edge)) continue;

            Node targetNode = getUnconnectedEndNode(edge);
            if (targetNode != null && !targetNode.hasBuilding()) {
                double score = scoreNodeForExpansion(targetNode);
                if (score > bestScore) {
                    bestScore = score;
                    bestEdgeId = i;
                }
            }
        }
        
        if (bestEdgeId == -1) {
            for (int i = 0; i < state.getBoard().getEdges().size(); i++) {
                if (isLegalMainPhaseEdgePlacement(state.getBoard().getEdges().get(i))) return i;
            }
        }
        return bestEdgeId;
    }

    private boolean isLegalNodePlacement(Node node) {
        if (node.hasBuilding()) return false;
        for (Edge e : node.getAdjacentEdges()) {
            Node adjacentNode = (e.getStartNode() == node) ? e.getEndNode() : e.getStartNode();
            if (adjacentNode.hasBuilding()) return false;
        }
        return true;
    }

    private boolean isLegalMainPhaseWatchPostPlacement(Node node) {
        return isLegalNodePlacement(node) && hasConnectedPipe(node);
    }

    private boolean isLegalSetupEdgePlacement(Edge edge, GameState state) {
        if (edge.hasPipe()) return false;
        
        if (lastBuiltSetupNodeId != -1) {
            Node justBuiltNode = state.getBoard().getNodes().get(lastBuiltSetupNodeId);
            if (edge.getStartNode() != justBuiltNode && edge.getEndNode() != justBuiltNode) {
                return false;
            }
        }

        boolean startHasOurBuilding = edge.getStartNode().hasBuilding() && edge.getStartNode().getBuilding().getOwner() == this;
        boolean endHasOurBuilding = edge.getEndNode().hasBuilding() && edge.getEndNode().getBuilding().getOwner() == this;
        return startHasOurBuilding || endHasOurBuilding;
    }

    private boolean isLegalMainPhaseEdgePlacement(Edge edge) {
        if (edge.hasPipe()) return false;
        boolean startConnected = (edge.getStartNode().hasBuilding() && edge.getStartNode().getBuilding().getOwner() == this) ||
                                hasAdjacentPipe(edge.getStartNode());
        boolean endConnected = (edge.getEndNode().hasBuilding() && edge.getEndNode().getBuilding().getOwner() == this) ||
                              hasAdjacentPipe(edge.getEndNode());
        return startConnected || endConnected;
    }

    private boolean hasConnectedPipe(Node node) {
        for (Edge edge : node.getAdjacentEdges()) {
            if (edge.hasPipe() && edge.getPipe().getOwner() == this) return true;
        }
        return false;
    }

    private boolean hasAdjacentPipe(Node node) {
        if (node.hasBuilding() && node.getBuilding().getOwner() != this) return false;
        return hasConnectedPipe(node);
    }

    private Node getUnconnectedEndNode(Edge edge) {
        Node start = edge.getStartNode();
        Node end = edge.getEndNode();
        if (start.hasBuilding() && start.getBuilding().getOwner() == this) return end;
        if (hasConnectedPipe(start)) return end;
        return start;
    }

    private boolean hasTileTouching(Tile tile, Bot bot) {
        for (Node node : tile.getCornerNodes()) {
            if (node.hasBuilding() && node.getBuilding().getOwner() == bot) return true;
        }
        return false;
    }

    public void printSetupMetrics(GameState state) {
        double wb = 0, ow = 0, prob = 0;
        Set<TerrainType> types = new HashSet<>();
        for (Node n : state.getBoard().getNodes()) {
            if (n.hasBuilding() && n.getBuilding().getOwner() == this) {
                for (Tile t : n.getAdjacentTiles()) {
                    if (t.getType() == TerrainType.HUTAN || t.getType() == TerrainType.BUKIT) wb++;
                    if (t.getType() == TerrainType.GUNUNG || t.getType() == TerrainType.LADANG) ow++;
                    types.add(t.getType());
                    prob += getProbabilityWeight(t.getNumber());
                }
            }
        }
        System.out.printf("Bot %s - WB: %.0f, OW: %.0f, Diversity: %d, Probability: %.1f%n", getName(), wb, ow, types.size(), prob);
    }
}