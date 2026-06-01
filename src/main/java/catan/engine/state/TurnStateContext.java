package catan.engine.state;

import catan.dialog.DialogController;
import catan.model.graph.Node;
import catan.model.state.GameStateImpl;
import catan.service.BuildService;
import catan.service.RobberService;

public interface TurnStateContext {
    GameStateImpl getGameState();
    BuildService getBuildService();
    RobberService getRobberService();
    boolean isInitialSetupWatchPostBuilt();
    void setInitialSetupWatchPostBuilt(boolean built);
    default void grantInitialSetupResources(Node node) {
    }
    void finishInitialSetupTurn();
    void refreshGameView();
    void log(String message);
    void showBuildConfirmation(String assetName, Runnable onConfirm);
    DialogController showDialog(String fxmlPath);
    void closeDialog();
    void showTurnTransitionForCurrentPlayer();
    void resetTurnTimer();
    int incrementFreeRoadsBuilt();
    void resetFreeRoadsBuilt();
}
