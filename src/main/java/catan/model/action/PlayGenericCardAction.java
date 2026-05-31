package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class PlayGenericCardAction implements Action {
    private final int cardIndex;

    public PlayGenericCardAction(int cardIndex) {
        this.cardIndex = cardIndex;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.playExperimentCard(cardIndex);
    }
}
