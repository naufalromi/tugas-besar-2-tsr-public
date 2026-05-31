package catan.controller;

import catan.api.Player;
import catan.model.value.ResourceType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class BottomBarController {

    @FXML private HBox resourceBar;
    @FXML private Label timerLabel;

    private MainGameController mainController;

    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    public void updateTimerLabel(int secondsRemaining) {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    public void updateResourceBar(Player currentPlayer) {
        resourceBar.getChildren().clear();
        resourceBar.setSpacing(15);

        String[] resources = {"KAYU", "BATA", "GANDUM", "BIJIH", "PISANG"};
        String[] icons = {"🌲", "🧱", "🌾", "⛰️", "🍌"};
        String[] colors = {"#d4e4bc", "#f1e3b5", "#f9f2d1", "#e2e2e2", "#fff9c4"};
        ResourceType[] types = {
                ResourceType.KAYU,
                ResourceType.BATUBATA,
                ResourceType.GANDUM,
                ResourceType.BIJIH,
                ResourceType.BANANA
        };

        for (int i = 0; i < resources.length; i++) {
            int count = currentPlayer.getResourceCount(types[i]);
            StackPane card = createResourceCard(resources[i], icons[i], count, colors[i]);
            resourceBar.getChildren().add(card);
        }
    }

    private StackPane createResourceCard(String name, String iconText, int count, String color) {
        StackPane stack = new StackPane();
        VBox box = new VBox(5);
        box.getStyleClass().add("resource-card");
        box.setStyle("-fx-background-color: " + color + ";");

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;");

        Label icon = new Label(iconText);
        icon.setStyle("-fx-font-size: 20px;");

        box.getChildren().addAll(icon, nameLabel);

        Label badge = new Label(String.valueOf(count));
        badge.getStyleClass().add("resource-badge");

        stack.getChildren().addAll(box, badge);
        return stack;
    }

    // --- BINDING TOMBOL KE MAIN CONTROLLER ---

    @FXML private void handleShowBuildingCosts() {
        if (mainController != null) mainController.showDialog("dialogs/BuildingCostDialog.fxml");
    }

    @FXML private void handleTradeMenu() {
        if (mainController != null) mainController.showDialog("dialogs/TradeDialog.fxml");
    }

    @FXML private void handleDevCards() {
        if (mainController != null) mainController.showDialog("dialogs/DevCardDialog.fxml");
    }

    @FXML private void handleSetDice() {
        if (mainController != null) mainController.showDialog("dialogs/SetDiceDialog.fxml");
    }

    @FXML private void handleRollDice() {
        if (mainController != null) mainController.handleRollDice();
    }

    @FXML private void handleEndTurn() {
        if (mainController != null) mainController.handleEndTurn();
    }
    @FXML
    private void handleLoadPlugin(ActionEvent event) {
        if (mainController == null || mainController.getGameState() == null) {
            System.err.println("Cannot load plugin: MainController or GameState is missing.");
            return;
        }

        Window currentWindow = ((Node) event.getSource()).getScene().getWindow();
        PluginController pluginDialog = new PluginController(mainController.getGameState());
        pluginDialog.handleLoadPluginButton(currentWindow);
    }
    /*************
     * DEBUG METHOD
     * *************/
//    @FXML private void handleDebugWin() { if (mainController != null) mainController.debugTriggerWin(); }
}
