package catan.engine.state;

import catan.api.Player;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;

abstract class AbstractTurnState implements TurnState {
    protected final TurnStateContext context;

    protected AbstractTurnState(TurnStateContext context) {
        this.context = context;
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        context.log("Bangunan hanya bisa dibuat setelah lempar dadu.");
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        context.log("Pipa hanya bisa dibuat setelah lempar dadu.");
    }

    @Override
    public boolean buildWatchPost(Node node, int nodeId) {
        handleNodeClicked(node, nodeId);
        return false;
    }

    @Override
    public boolean buildPipe(Edge edge, int edgeId) {
        handleEdgeClicked(edge, edgeId);
        return false;
    }

    @Override
    public boolean shouldRunTurnTimer() {
        return true;
    }

    @Override
    public boolean shouldShowBottomBar() {
        return true;
    }

    @Override
    public boolean canUseTurnActions() {
        return true;
    }

    @Override
    public String getBlockedTurnActionMessage() {
        return "";
    }

    @Override
    public boolean isInitialSetup() {
        return false;
    }

    @Override
    public boolean isMovingRobber() {
        return false;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public void afterExperimentCardPlayed() {
    }

    @Override
    public void handleTileClicked(Tile tile, int tileId) {
    }

    @Override
    public void handleRollDice() {
        context.log("Dadu hanya bisa dilempar di awal giliran.");
    }

    @Override
    public boolean canRollDice() {
        return false;
    }

    @Override
    public void handleEndTurn() {
        context.getGameState().advanceToNextPlayer();
        context.resetTurnTimer();
        context.refreshGameView();
        Player nextPlayer = context.getGameState().getCurrentPlayer();
        context.log("Giliran berpindah ke " + nextPlayer.getName());
        context.showTurnTransitionForCurrentPlayer();
    }
}
