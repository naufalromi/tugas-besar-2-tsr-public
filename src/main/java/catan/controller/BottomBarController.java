package catan.controller;

import catan.api.Player;
import catan.dialog.PluginController;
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

    @FXML private void handleSave() {
        if (mainController != null) mainController.save();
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
