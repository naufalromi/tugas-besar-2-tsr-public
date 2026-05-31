package catan.engine;

import catan.api.Player;
import catan.dialog.DialogController;
import catan.model.state.GameStateImpl;

public interface GameView {
    DialogController showDialog(String fxmlPath);
    void closeDialog();
    void log(String message);
    void updateTimerLabel(int secondsRemaining);
    void setBottomBarVisible(boolean visible);
    void showTurnTransition(Player player);
    void showResult(GameStateImpl gameState, Player winner, String playTime);
}
