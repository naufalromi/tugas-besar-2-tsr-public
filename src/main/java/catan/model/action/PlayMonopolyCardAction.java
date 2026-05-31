package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;
import catan.model.value.ResourceType;

public class PlayMonopolyCardAction implements Action {
    private final int cardIndex;
    private final ResourceType targetResource;

    public PlayMonopolyCardAction(int cardIndex, ResourceType targetResource) {
        this.cardIndex = cardIndex;
        this.targetResource = targetResource;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.playExperimentCard(cardIndex, targetResource);
    }
}
