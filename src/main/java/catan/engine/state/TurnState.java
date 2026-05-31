package catan.engine.state;

import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;

public interface TurnState {
    void handleNodeClicked(Node node, int nodeId);
    void handleEdgeClicked(Edge edge, int edgeId);
    void handleTileClicked(Tile tile, int tileId);
    void handleRollDice();
    void handleEndTurn();
    boolean canRollDice();
    boolean buildWatchPost(Node node, int nodeId);
    boolean buildPipe(Edge edge, int edgeId);
    boolean shouldRunTurnTimer();
    boolean shouldShowBottomBar();
    boolean canUseTurnActions();
    String getBlockedTurnActionMessage();
    boolean isInitialSetup();
    boolean isMovingRobber();
    boolean isGameOver();
    void afterExperimentCardPlayed();
}
