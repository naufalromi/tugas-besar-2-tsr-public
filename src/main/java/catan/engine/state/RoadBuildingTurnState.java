package catan.engine.state;

import catan.exceptions.MoneyNotInsufficient;
import catan.exceptions.NoMoreAssetException;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.value.TurnPhase;

public class RoadBuildingTurnState extends AbstractTurnState {
    public RoadBuildingTurnState(TurnStateContext context) {
        super(context);
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        context.log("Mode Road Building: hanya bisa membangun Pipa.");
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        if (!context.getBuildService().canBuildOnEdge(edge)) {
            context.log("Mode Road Building: Edge " + edgeId + " sudah memiliki Pipa.");
            return;
        }

        context.showBuildConfirmation("Pipa", () -> buildPipe(edge, edgeId));
    }

    @Override
    public boolean buildPipe(Edge edge, int edgeId) {
        if (!context.getBuildService().canBuildOnEdge(edge)) {
            context.log("Mode Road Building: Edge " + edgeId + " sudah memiliki Pipa.");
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
                + " membangun Pipa gratis di Edge " + edgeId);
        int built = context.incrementFreeRoadsBuilt();
        if (built >= 2) {
            context.getGameState().setTurnPhase(TurnPhase.MAIN_PHASE);
            context.resetFreeRoadsBuilt();
            context.log("Road Building selesai. Kembali ke main phase.");
        } else {
            context.log("Silakan bangun Pipa gratis ke-2.");
        }
        context.refreshGameView();
        return true;
    }

    @Override
    public void handleRollDice() {
        context.log("Selesaikan Road Building terlebih dahulu.");
    }

    @Override
    public void handleEndTurn() {
        context.log("Selesaikan Road Building terlebih dahulu.");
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
        return "Selesaikan Road Building terlebih dahulu.";
    }

    @Override
    public void afterExperimentCardPlayed() {
        context.closeDialog();
        context.resetFreeRoadsBuilt();
        context.log("Road Building aktif. Pilih dua edge untuk membangun Pipa gratis.");
    }
}
