package catan.model.action;

import catan.api.Action;
import catan.controller.MainGameController;
import catan.model.value.TurnPhase;

public class EndInitialSetupAction implements Action {
    @Override
    public void execute(MainGameController controller) {
        controller.finishInitialSetupTurn();
    }
}