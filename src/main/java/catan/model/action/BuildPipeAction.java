package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class BuildPipeAction implements Action {
    private final int targetEdgeId;

    public BuildPipeAction(int targetEdgeId) {
        this.targetEdgeId = targetEdgeId;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.buildPipe(targetEdgeId);
    }
}
