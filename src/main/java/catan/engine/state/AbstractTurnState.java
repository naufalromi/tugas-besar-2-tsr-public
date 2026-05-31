package catan.engine.state;

import catan.api.Player;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.TurnPhase;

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
    public void handleTileClicked(Tile tile, int tileId) {
    }

    @Override
    public void handleRollDice() {
        context.log("Dadu hanya bisa dilempar di awal giliran.");
    }

    @Override
    public void handleEndTurn() {
        TurnPhase phase = context.getGameState().getTurnPhase();
        if (phase == TurnPhase.MOVING_ROBBER) {
            context.log("Pindahkan Nimon terlebih dahulu.");
            return;
        }
        if (phase == TurnPhase.ROAD_BUILDING) {
            context.log("Selesaikan Road Building terlebih dahulu.");
            return;
        }
        if (phase == TurnPhase.INITIAL_SETUP) {
            context.log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa untuk mengakhiri giliran.");
            return;
        }

        context.getGameState().advanceToNextPlayer();
        context.resetTurnTimer();
        context.refreshGameView();
        Player nextPlayer = context.getGameState().getCurrentPlayer();
        context.log("Giliran berpindah ke " + nextPlayer.getName());
        context.showTurnTransitionForCurrentPlayer();
    }
}
