package catan.model.action;

import catan.api.Action;
import catan.controller.MainGameController;

public class EndTurnAction implements Action {
    @Override
    public void execute(MainGameController controller) {
        controller.handleEndTurn();
    }
}