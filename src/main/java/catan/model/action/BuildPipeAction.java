package catan.model.action;

import catan.api.Action;
import catan.controller.MainGameController;
import catan.model.graph.Edge;

public class BuildPipeAction implements Action {
    private final int targetEdgeId;

    public BuildPipeAction(int targetEdgeId) {
        this.targetEdgeId = targetEdgeId;
    }

    @Override
    public void execute(MainGameController controller) {
        Edge edge = controller.getGameState().getBoard().getEdges().get(targetEdgeId);
        
        if (controller.getBuildService().canBuildOnEdge(edge)) {
            controller.getBuildService().buildPipe(edge);
            controller.log(controller.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + targetEdgeId);
            controller.updateAllUI();
        }
    }
}
