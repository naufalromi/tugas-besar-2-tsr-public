package catan.model.action;

import catan.api.Action;
import catan.controller.MainGameController;
import catan.model.value.DiceRoll;

public class RollDiceAction implements Action {
    @Override
    public void execute(MainGameController controller) {
        DiceRoll roll = controller.rollDice();
        if (roll != null) {
            controller.applyDiceRoll(roll);
        }
    }
}