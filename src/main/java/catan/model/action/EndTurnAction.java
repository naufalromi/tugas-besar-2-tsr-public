package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class EndTurnAction implements Action {
    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.handleEndTurn();
    }
}
