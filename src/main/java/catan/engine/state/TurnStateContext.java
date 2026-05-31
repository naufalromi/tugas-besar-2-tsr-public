package catan.engine.state;

import catan.dialog.DialogController;
import catan.model.state.GameStateImpl;
import catan.service.BuildService;
import catan.service.RobberService;

public interface TurnStateContext {
    GameStateImpl getGameState();
    BuildService getBuildService();
    RobberService getRobberService();
    boolean isInitialSetupWatchPostBuilt();
    void setInitialSetupWatchPostBuilt(boolean built);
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
