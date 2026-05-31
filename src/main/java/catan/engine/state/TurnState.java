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
}
