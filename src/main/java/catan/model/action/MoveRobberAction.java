package catan.model.action;

import catan.api.Action;
import catan.api.Player;
import catan.engine.GameEngine;

public class MoveRobberAction implements Action {
    private final int targetTileId;
    private final Player victim;

    /**
     * @param targetTileId The index of the tile to move the Nimon (robber) to.
     * @param victim The player to steal from, or null to skip stealing.
     */
    public MoveRobberAction(int targetTileId, Player victim) {
        this.targetTileId = targetTileId;
        this.victim = victim;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.handleTileClicked(targetTileId);
        if (victim != null) {
            gameEngine.stealFromPlayer(victim);
        } else {
            gameEngine.skipRobberSteal();
        }
        gameEngine.closeDialog();
    }
}