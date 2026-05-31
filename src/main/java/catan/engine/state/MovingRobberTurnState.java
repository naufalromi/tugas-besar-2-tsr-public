package catan.engine.state;

import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;

public class MovingRobberTurnState extends AbstractTurnState {
    public MovingRobberTurnState(TurnStateContext context) {
        super(context);
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        context.log("Fase Nimon: pilih tile, bukan node bangunan.");
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        context.log("Fase Nimon: pilih tile, bukan pipa.");
    }

    @Override
    public void handleTileClicked(Tile tile, int tileId) {
        try {
            context.getRobberService().moveRobber(context.getGameState(), tile);
        } catch (IllegalArgumentException exception) {
            context.log("Nimon gagal dipindahkan: " + exception.getMessage());
            return;
        }

        context.refreshGameView();
        context.log("Nimon dipindahkan ke tile (" + tile.getCol() + ", " + tile.getRow() + ").");
        context.showDialog("dialogs/RobberDialog.fxml");
    }

    @Override
    public void handleRollDice() {
        context.log("Selesaikan pemindahan Nimon terlebih dahulu.");
    }

    @Override
    public void handleEndTurn() {
        context.log("Pindahkan Nimon terlebih dahulu.");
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
        return "Selesaikan pemindahan Nimon terlebih dahulu.";
    }

    @Override
    public boolean isMovingRobber() {
        return true;
    }

    @Override
    public void afterExperimentCardPlayed() {
        context.log("Silahkan pilih tile untuk didatangi robber.");
    }
}
