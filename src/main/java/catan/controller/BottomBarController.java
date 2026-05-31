package catan.controller;

import catan.api.Player;
import catan.dialog.PluginController;
import catan.model.value.ResourceType;
import catan.model.state.GameStateImpl;
import catan.engine.GameEngine;
import catan.engine.observer.GameStateObserver;
import catan.util.GameSnap;
import catan.util.JsonSaveStorage;
import catan.util.SaveLoadManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class BottomBarController implements GameStateObserver {

    @FXML private HBox resourceBar;
    @FXML private Label timerLabel;

    private GameEngine gameEngine;

    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void updateTimerLabel(int secondsRemaining) {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    public void updateResourceBar(Player currentPlayer) {
        if (currentPlayer == null) {
            return;
        }

        resourceBar.getChildren().clear();
        resourceBar.setSpacing(15);

        String[] resources = {"KAYU", "BATA", "GANDUM", "BIJIH", "PISANG"};
        String[] cssClasses = {"kayu", "bata", "gandum", "bijih", "pisang"};
        ResourceType[] types = {
                ResourceType.KAYU,
                ResourceType.BATUBATA,
                ResourceType.GANDUM,
                ResourceType.BIJIH,
                ResourceType.BANANA
        };

        for (int i = 0; i < resources.length; i++) {
            int count = currentPlayer.getResourceCount(types[i]);
            StackPane card = createResourceCard(resources[i], count, "card-" + cssClasses[i]);
            resourceBar.getChildren().add(card);
        }
    }

    private StackPane createResourceCard(String name, int count, String customCssClass) {
        StackPane stack = new StackPane();
        VBox box = new VBox(5);

        box.getStyleClass().addAll("resource-card", customCssClass);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("resource-label");

        box.getChildren().add(nameLabel);

        Label badge = new Label(String.valueOf(count));
        badge.getStyleClass().add("resource-badge");

        stack.getChildren().addAll(box, badge);
        return stack;
    }

    @Override
    public void onGameStateChanged(GameStateImpl gameState) {
        if (gameState != null) {
            updateResourceBar(gameState.getCurrentPlayer());
        }
    }

    @FXML private void handleShowBuildingCosts() {
        if (gameEngine != null) gameEngine.showDialog("dialogs/BuildingCostDialog.fxml");
    }

    @FXML private void handleTradeMenu() {
        if (gameEngine != null) gameEngine.showDialog("dialogs/TradeDialog.fxml");
    }

    @FXML private void handleDevCards() {
        if (gameEngine != null) gameEngine.showDialog("dialogs/DevCardDialog.fxml");
    }

    @FXML private void handleSetDice() {
        if (gameEngine != null) gameEngine.showDialog("dialogs/SetDiceDialog.fxml");
    }

    @FXML private void handleRollDice() {
        if (gameEngine != null) gameEngine.handleRollDice();
    }

    @FXML private void handleEndTurn() {
        if (gameEngine != null) gameEngine.handleEndTurn();
    }

    @FXML private void handleSave() {
        if (gameEngine == null || gameEngine.getGameState() == null) {
            System.err.println("Cannot save: engine or game state missing.");
            return;
        }

        GameStateImpl state = gameEngine.getGameState();
        GameSnap snap = state.createSnapshot();
        try {
            Files.createDirectories(Paths.get("saves"));
            Path savePath = Paths.get("saves", "game_" + System.currentTimeMillis() + ".json");
            SaveLoadManager manager = new SaveLoadManager(new JsonSaveStorage());
            manager.save(snap, savePath);
            System.out.println("Game saved successfully to " + savePath.getFileName());
        } catch (IOException e) {
            System.err.println("Failed to save game: " + e.getMessage());
        }
    }

    @FXML
    private void handleLoadPlugin(ActionEvent event) {
        if (gameEngine == null || gameEngine.getGameState() == null) {
            System.err.println("Cannot load plugin: MainController or GameState is missing.");
            return;
        }

        Window currentWindow = ((Node) event.getSource()).getScene().getWindow();
        PluginController pluginDialog = new PluginController(gameEngine);
        pluginDialog.handleLoadPluginButton(currentWindow);
    }
    @FXML
    private void handleDeclareWin() {
        if (gameEngine != null) {
            gameEngine.handleDeclareWin();
        }
    }
    /*************
     * DEBUG METHOD
     * *************/
//    @FXML private void handleDebugWin() { if (gameEngine != null) gameEngine.handleDeclareWin(); }
}
