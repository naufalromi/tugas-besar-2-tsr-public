package catan.engine.state;

import catan.exceptions.MoneyNotInsufficient;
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

            context.log(context.getGameState().getCurrentPlayer().getName()
                    + " membangun Pos Pantau di Node " + nodeId);
            context.refreshGameView();
        });
    }

    @Override
    public void handleEdgeClicked(Edge edge, int edgeId) {
        if (!context.getBuildService().canBuildOnEdge(edge)) {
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
        });
    }
}
