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
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.state.PlayerImpl;
import catan.model.value.ResourceType;
import catan.model.value.TurnPhase;

public class GamblerBot extends PlayerImpl implements Bot {

    private boolean builtWPThisSetupTurn = false;
    private boolean builtPipeThisSetupTurn = false;

    public GamblerBot(String name, String color) {
        super(name, color);
    }

    @Override
    public Action takeTurn(GameState state) {
        TurnPhase phase = state.getTurnPhase();
    
        if (phase == TurnPhase.INITIAL_SETUP) {
            if (!builtWPThisSetupTurn) {
                for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
                    Node node = state.getBoard().getNodes().get(i);
                    if (isLegalNodePlacement(node)) {
                        builtWPThisSetupTurn = true; 
                        return new BuildWatchPostAction(i);
                    }
                }
            }
            else if (!builtPipeThisSetupTurn) {
                for (int i = 0; i < state.getBoard().getEdges().size(); i++) {
                    Edge edge = state.getBoard().getEdges().get(i);
                    if (isLegalSetupEdgePlacement(edge)) {
                        builtPipeThisSetupTurn = true; 
                        return new BuildPipeAction(i);
                    }
                }
            }
            else {
                builtWPThisSetupTurn = false;
                builtPipeThisSetupTurn = false;
                return new EndInitialSetupAction();
            }
        }
        
        if (phase == TurnPhase.WAITING_FOR_DICE) {
            return new RollDiceAction();
        }
        
        if (phase == TurnPhase.MAIN_PHASE) {
            
            if (hasResourcesForCard()) {
                return new BuyCardAction();
            }
            if (hasResourcesForWatchPost()) {
                for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
                    Node node = state.getBoard().getNodes().get(i);
                    if (isLegalMainPhaseWatchPostPlacement(node)) {
                        return new BuildWatchPostAction(i);
                    }
                }
            }
            
            return new EndTurnAction();
        }
        if (phase == TurnPhase.MOVING_ROBBER) {
            catan.model.graph.Tile currentRobberTile = state.getBoard().getRobberTile();
            
            for (int i = 0; i < state.getBoard().getTiles().size(); i++) {
                catan.model.graph.Tile tile = state.getBoard().getTiles().get(i);
                if (tile != currentRobberTile && tile.getType() != catan.model.value.TerrainType.LAUT) {
                    return new MoveRobberAction(i, null);
                }
            }
        }

        return new EndTurnAction();
    }
    private boolean hasResourcesForCard() {
        return getResourceCount(ResourceType.BIJIH) >= 1 &&
               getResourceCount(ResourceType.GANDUM) >= 1 &&
               getResourceCount(ResourceType.BANANA) >= 1;
    }

    private boolean hasResourcesForWatchPost() {
        return getResourceCount(ResourceType.KAYU) >= 1 &&
               getResourceCount(ResourceType.BATUBATA) >= 1 &&
               getResourceCount(ResourceType.BANANA) >= 1 &&
               getResourceCount(ResourceType.GANDUM) >= 1;
    }

    private boolean isLegalNodePlacement(Node node) {
        if (node.hasBuilding()) return false;
        for (Edge e : node.getAdjacentEdges()) {
            Node adjacentNode = (e.getStartNode() == node) ? e.getEndNode() : e.getStartNode();
            if (adjacentNode.hasBuilding()) {
                return false;
            }
        }
        return true;
    }

    private boolean isLegalMainPhaseWatchPostPlacement(Node node) {
        return isLegalNodePlacement(node) && hasConnectedPipe(node);
    }

    private boolean hasConnectedPipe(Node node) {
        for (Edge edge : node.getAdjacentEdges()) {
            if (edge.hasPipe() && edge.getPipe().getOwner() == this) {
                return true;
            }
        }
        return false;
    }

    private boolean isLegalSetupEdgePlacement(Edge edge) {
        if (edge.hasPipe()) return false;
        boolean startHasOurBuilding = edge.getStartNode().hasBuilding() && edge.getStartNode().getBuilding().getOwner() == this;
        boolean endHasOurBuilding = edge.getEndNode().hasBuilding() && edge.getEndNode().getBuilding().getOwner() == this;
        return startHasOurBuilding || endHasOurBuilding;
    }

    @Override
    public void printSetupMetrics(GameState state) {
        System.out.println("Bot " + getName() + " - No metrics implemented for GamblerBot.");
    }
    }