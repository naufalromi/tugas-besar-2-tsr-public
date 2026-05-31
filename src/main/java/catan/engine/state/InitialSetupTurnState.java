package catan.engine.state;

import catan.exceptions.MoneyNotInsufficient;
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

        context.showBuildConfirmation("Pos Pantau", () -> {
            try {
                context.getBuildService().buildWatchPost(node);
            } catch (MoneyNotInsufficient exception) {
                context.log("Gagal membangun Pos Pantau: resource tidak cukup.");
                return;
            } catch (IllegalArgumentException exception) {
                context.log("Gagal membangun Pos Pantau: " + exception.getMessage());
                return;
            }

            context.setInitialSetupWatchPostBuilt(true);
            context.log(context.getGameState().getCurrentPlayer().getName()
                    + " membangun Pos Pantau di Node " + nodeId);
            context.refreshGameView();
        });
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
            try {
                context.getBuildService().buildPipe(edge);
            } catch (MoneyNotInsufficient exception) {
                context.log("Gagal membangun Pipa: resource tidak cukup.");
                return;
            } catch (IllegalArgumentException exception) {
                context.log("Gagal membangun Pipa: " + exception.getMessage());
                return;
            }

            context.log(context.getGameState().getCurrentPlayer().getName()
                    + " membangun Pipa di Edge " + edgeId);
            context.refreshGameView();
            Platform.runLater(context::finishInitialSetupTurn);
        });
    }

    @Override
    public void handleRollDice() {
        context.log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa sebelum lempar dadu.");
    }

    @Override
    public void handleEndTurn() {
        context.log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa untuk mengakhiri giliran.");
    }
}
