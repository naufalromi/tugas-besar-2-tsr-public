package catan.plugin_example.bot;

import catan.api.Action;
import catan.api.Bot;
import catan.api.GameState;
import catan.model.action.BuildWatchPostAction;
import catan.model.action.EndTurnAction;
import catan.model.action.RollDiceAction;
import catan.model.graph.Node;
import catan.model.state.PlayerImpl;
import catan.model.value.ResourceType;
import catan.model.value.TurnPhase;

public class DummyBot extends PlayerImpl implements Bot {

    public DummyBot(String name, String color) {
        super(name, color);
    }

    @Override
    public Action takeTurn(GameState state) {
        TurnPhase phase = state.getTurnPhase();

        if (phase == TurnPhase.WAITING_FOR_DICE) {
            return new RollDiceAction();
        }
        if (phase == TurnPhase.MAIN_PHASE) {
            
            if (hasResourcesForWatchPost()) {
                for (int i = 0; i < state.getBoard().getNodes().size(); i++) {
                    Node node = state.getBoard().getNodes().get(i);
                    
                    if (!node.hasBuilding()) { 
                        return new BuildWatchPostAction(i);
                    }
                }
            }
            return new EndTurnAction();
        }
        return new EndTurnAction();
    }

    /**
     * Helper method for basic check of resources
     */
    private boolean hasResourcesForWatchPost() {
        return getResourceCount(ResourceType.KAYU) >= 1 &&
               getResourceCount(ResourceType.BATUBATA) >= 1 &&
               getResourceCount(ResourceType.BANANA) >= 1 &&
               getResourceCount(ResourceType.GANDUM) >= 1;
    }
}