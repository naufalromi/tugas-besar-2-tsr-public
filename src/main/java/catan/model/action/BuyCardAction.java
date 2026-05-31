package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class BuyCardAction implements Action {
    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.buyExperimentCard();
    }
}
