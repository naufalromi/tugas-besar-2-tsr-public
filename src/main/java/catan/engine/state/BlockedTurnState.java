package catan.engine.state;

import catan.model.graph.Edge;
import catan.model.graph.Node;

public class BlockedTurnState extends AbstractTurnState {
    private final String message;

    public BlockedTurnState(TurnStateContext context, String message) {
        super(context);
        this.message = message;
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
}
