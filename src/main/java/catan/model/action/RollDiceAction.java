package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;
import catan.model.value.DiceRoll;

public class RollDiceAction implements Action {
    @Override
    public void execute(GameEngine gameEngine) {
        DiceRoll roll = gameEngine.rollDice();
        if (roll != null) {
            gameEngine.applyDiceRoll(roll);
        }
    }
}
