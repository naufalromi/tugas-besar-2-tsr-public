package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class UpgradeToLaboratoryAction implements Action {
    private final int targetNodeId;

    public UpgradeToLaboratoryAction(int targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.upgradeToLaboratory(targetNodeId);
    }
}
