package catan.engine.state;

import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;

public class BlockedTurnState extends AbstractTurnState {
    private final String message;
    private final boolean gameOver;

    public BlockedTurnState(TurnStateContext context, String message) {
        this(context, message, false);
    }

    public BlockedTurnState(TurnStateContext context, String message, boolean gameOver) {
        super(context);
        this.message = message;
        this.gameOver = gameOver;
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        context.log(message);
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        context.log(message);
    }

    @Override
    public void handleRollDice() {
        context.log(message);
    }

    @Override
    public void handleEndTurn() {
        context.log(message);
    }

    @Override
    public void handleTileClicked(Tile tile, int tileId) {
        context.log(message);
    }

    @Override
    public boolean shouldRunTurnTimer() {
        return false;
    }

    @Override
    public boolean shouldShowBottomBar() {
        return false;
    }

    @Override
    public boolean canUseTurnActions() {
        return false;
    }

    @Override
    public String getBlockedTurnActionMessage() {
        return message;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }
}
