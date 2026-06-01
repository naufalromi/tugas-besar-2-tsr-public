package catan.engine.state;

import catan.exceptions.MoneyNotInsufficient;
import catan.exceptions.NoMoreAssetException;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import javafx.application.Platform;

public class InitialSetupTurnState extends AbstractTurnState {
    public InitialSetupTurnState(TurnStateContext context) {
        super(context);
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        if (context.isInitialSetupWatchPostBuilt()) {
            context.log("Initial setup: Pos Pantau sudah dibangun. Sekarang bangun 1 Pipa.");
            return;
        }
        if (node.hasBuilding()) {
            context.log("Initial setup: Node " + nodeId + " sudah memiliki bangunan.");
            return;
        }

        context.showBuildConfirmation("Pos Pantau", () -> buildWatchPost(node, nodeId));
    }

    @Override
    public boolean buildWatchPost(Node node, int nodeId) {
        if (context.isInitialSetupWatchPostBuilt()) {
            context.log("Initial setup: Pos Pantau sudah dibangun. Sekarang bangun 1 Pipa.");
            return false;
        }

        if (node.hasBuilding()) {
            context.log("Initial setup: Node " + nodeId + " sudah memiliki bangunan.");
            return false;
        }

        try {
            context.getBuildService().buildWatchPost(node);
        } catch (MoneyNotInsufficient exception) {
            context.log("Gagal membangun Pos Pantau: resource tidak cukup.");
            return false;
        } catch (NoMoreAssetException exception) {
            context.log("Gagal membangun Pos Pantau: " + exception.getMessage());
            return false;
        } catch (IllegalArgumentException exception) {
            context.log("Gagal membangun Pos Pantau: " + exception.getMessage());
            return false;
        }

        context.setInitialSetupWatchPostBuilt(true);
        context.log(context.getGameState().getCurrentPlayer().getName()
                + " membangun Pos Pantau di Node " + nodeId);
        if (isSecondInitialSetupRound()) {
            context.grantInitialSetupResources(node);
        }
        context.refreshGameView();
        return true;
    }

    private boolean isSecondInitialSetupRound() {
        int totalPlayers = context.getGameState().getAllPlayers().size();
        int completedTurns = context.getGameState().getInitialSetupTurnsCompleted();
        return totalPlayers > 0
                && completedTurns >= totalPlayers
                && completedTurns < totalPlayers * 2;
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        if (!context.isInitialSetupWatchPostBuilt()) {
            context.log("Initial setup: bangun Pos Pantau terlebih dahulu.");
            return;
        }
        if (!context.getBuildService().canBuildOnEdge(edge)) {
            context.log("Initial setup: Edge " + edgeId + " sudah memiliki Pipa.");
            return;
        }

        context.showBuildConfirmation("Pipa", () -> {
            if (buildPipe(edge, edgeId)) {
                Platform.runLater(context::finishInitialSetupTurn);
            }
        });
    }

    @Override
    public boolean buildPipe(Edge edge, int edgeId) {
        if (!context.isInitialSetupWatchPostBuilt()) {
            context.log("Initial setup: bangun Pos Pantau terlebih dahulu.");
            return false;
        }

        if (!context.getBuildService().canBuildOnEdge(edge)) {
            context.log("Initial setup: Edge " + edgeId + " sudah memiliki Pipa.");
            return false;
        }

        try {
            context.getBuildService().buildPipe(edge);
        } catch (MoneyNotInsufficient exception) {
            context.log("Gagal membangun Pipa: resource tidak cukup.");
            return false;
        } catch (NoMoreAssetException exception) {
            context.log("Gagal membangun Pipa: " + exception.getMessage());
            return false;
        } catch (IllegalArgumentException exception) {
            context.log("Gagal membangun Pipa: " + exception.getMessage());
            return false;
        }

        context.log(context.getGameState().getCurrentPlayer().getName()
                + " membangun Pipa di Edge " + edgeId);
        context.refreshGameView();
        return true;
    }

    @Override
    public void handleRollDice() {
        context.log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa sebelum lempar dadu.");
    }

    @Override
    public void handleEndTurn() {
        context.log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa untuk mengakhiri giliran.");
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
    public boolean isInitialSetup() {
        return true;
    }
}
