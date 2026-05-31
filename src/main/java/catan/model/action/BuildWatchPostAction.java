package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;

public class BuildWatchPostAction implements Action {
    private final int targetNodeId;

    public BuildWatchPostAction(int targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.buildWatchPost(targetNodeId);
    }
}
