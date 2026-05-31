package catan.model.action;

import catan.api.Action;
import catan.controller.MainGameController;
import catan.model.graph.Node;

public class BuildWatchPostAction implements Action {
    private final int targetNodeId;

    public BuildWatchPostAction(int targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    @Override
    public void execute(MainGameController controller) {
        Node node = controller.getGameState().getBoard().getNodes().get(targetNodeId);
        
        if (controller.getBuildService().canBuildOnNode(node)) {
            controller.getBuildService().buildWatchPost(node);
            controller.log(controller.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + targetNodeId);
            controller.updateAllUI();
        }
    }
}