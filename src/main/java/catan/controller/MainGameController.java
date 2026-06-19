package catan.controller;

import java.io.IOException;
import java.util.List;

import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.dialog.DialogController;
import catan.dialog.TurnTransitionController;
import catan.engine.GameEngine;
import catan.engine.GameView;
import catan.model.state.GameStateImpl;
import catan.util.GameSnap;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

public class MainGameController {
    @FXML private BoardController boardController;
    @FXML private SidebarController sidebarController;
    @FXML private BottomBarController bottomBarController;
    @FXML private javafx.scene.Node bottomBar;
    @FXML private AnchorPane overlayLayer;

    private GameEngine gameEngine;

    @FXML
    public void initialize() {
        gameEngine = new GameEngine(new JavaFxGameView());
        gameEngine.addObserver(boardController);
        gameEngine.addObserver(sidebarController);
        gameEngine.addObserver(bottomBarController);

        if (boardController != null) {
            boardController.setGameEngine(gameEngine);
        }
        if (bottomBarController != null) {
            bottomBarController.setGameEngine(gameEngine);
        }
    }

    public void initializeGame(List<Player> players, MapGeneratorPlugin mapGenerator) {
        gameEngine.initializeGame(players, mapGenerator);
    }

    public void setGameState(GameStateImpl loadedGameState) {
        setGameState(loadedGameState, null);
    }

    public void setGameState(GameStateImpl loadedGameState, GameSnap snapshot) {
        gameEngine.setGameState(loadedGameState);
        if (snapshot != null && snapshot.remainingTurnTimeMs > 0) {
            gameEngine.setRemainingTurnTimeMs(snapshot.remainingTurnTimeMs);
        }
    }

    private void closeDialog() {
        overlayLayer.getChildren().clear();
        overlayLayer.setMouseTransparent(true);
    }

    private DialogController showDialog(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/" + fxmlPath));
            Parent root = loader.load();

            DialogController dialogController = null;
            Object controller = loader.getController();
            if (controller instanceof DialogController validController) {
                validController.setGameEngine(gameEngine);
                dialogController = validController;
            }

            overlayLayer.setMouseTransparent(false);
            overlayLayer.getChildren().setAll(root);
            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);
            return dialogController;
        } catch (IOException exception) {
            System.err.println("Gagal memuat dialog: " + fxmlPath);
            exception.printStackTrace();
            return null;
        }
    }

    private class JavaFxGameView implements GameView {
        @Override
        public DialogController showDialog(String fxmlPath) {
            return MainGameController.this.showDialog(fxmlPath);
        }

        @Override
        public void closeDialog() {
            MainGameController.this.closeDialog();
        }

        @Override
        public void log(String message) {
            if (sidebarController != null) {
                sidebarController.log(message);
            }
        }

        @Override
        public void updateTimerLabel(int secondsRemaining) {
            if (bottomBarController != null) {
                bottomBarController.updateTimerLabel(secondsRemaining);
            }
        }

        @Override
        public void setBottomBarVisible(boolean visible) {
            if (bottomBar == null) {
                return;
            }
            bottomBar.setVisible(visible);
            bottomBar.setManaged(visible);
        }

        @Override
        public void showTurnTransition(Player player) {
            // DialogController controller = showDialog("dialogs/TurnTransitionDialog.fxml");
            // if (controller instanceof TurnTransitionController turnController) {
            //     turnController.setupNextPlayer(player.getName(), player.getColor());
            // }
            if (gameEngine != null) {
                gameEngine.startTurn();
            }
        }

        @Override
        public void showResult(GameStateImpl gameState, Player winner, String playTime) {
            DialogController controller = showDialog("Result.fxml");
            if (controller instanceof ResultController resultController) {
                resultController.setupResult(gameState, winner, playTime);
            }
        }
    }
}
