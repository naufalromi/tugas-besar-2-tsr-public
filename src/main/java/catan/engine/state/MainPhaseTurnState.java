package catan.engine.state;

import catan.exceptions.MoneyNotInsufficient;
import catan.exceptions.NoMoreAssetException;
import catan.model.graph.Edge;
import catan.model.graph.Node;

public class MainPhaseTurnState extends AbstractTurnState {
    public MainPhaseTurnState(TurnStateContext context) {
        super(context);
    }

    @Override
    public void handleNodeClicked(Node node, int nodeId) {
        if (!context.getBuildService().canBuildOnNode(node)) {
            return;
        }

        if (node.hasBuilding()) {
            context.showBuildConfirmation("Laboratorium", () -> {
                try {
                    context.getBuildService().upgradeToLaboratory(node);
                } catch (MoneyNotInsufficient exception) {
                    context.log("Gagal membangun Laboratorium: resource tidak cukup.");
                    return;
                } catch (NoMoreAssetException exception) {
                    context.log("Gagal membangun Laboratorium: " + exception.getMessage());
                    return;
                } catch (IllegalArgumentException exception) {
                    context.log("Gagal membangun Laboratorium: " + exception.getMessage());
                    return;
                }

                context.log(context.getGameState().getCurrentPlayer().getName()
                        + " membangun Laboratorium di Node " + nodeId);
                context.refreshGameView();
            });
            return;
        }

        context.showBuildConfirmation("Pos Pantau", () -> buildWatchPost(node, nodeId));
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        if (!context.getBuildService().canBuildOnEdge(edge)) {
            return;
        }

        context.showBuildConfirmation("Pipa", () -> buildPipe(edge, edgeId));
    }

    @Override
    public boolean buildWatchPost(Node node, int nodeId) {
        if (node.hasBuilding()) {
            context.log("Gagal membangun Pos Pantau: Node " + nodeId + " sudah memiliki bangunan.");
            return false;
        }
        if (!context.getBuildService().canBuildOnNode(node)) {
            context.log("Gagal membangun Pos Pantau: lokasi tidak valid.");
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

        context.log(context.getGameState().getCurrentPlayer().getName()
                + " membangun Pos Pantau di Node " + nodeId);
        context.refreshGameView();
        return true;
    }

    @Override
    public boolean buildPipe(Edge edge, int edgeId) {
        if (!context.getBuildService().canBuildOnEdge(edge)) {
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
}
