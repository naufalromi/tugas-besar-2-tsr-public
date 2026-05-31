package catan.dialog;

import catan.api.ExperimentCard;
import catan.api.Player;
import catan.controller.MainGameController;
import catan.model.value.ResourceType;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.util.Map;

public class BuyDevCardController implements DialogController {
    @FXML private Label statusLabel;
    @FXML private Button confirmButton;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
        checkPlayerResources();
    }

    @FXML
    public void initialize() {
        statusLabel.setText("Checking player inventory...");
        confirmButton.setDisable(true);
    }

    private void checkPlayerResources() {
        if (mainController == null) {
            return;
        }

        Player activePlayer = mainController.getCurrentPlayer();
        Map<ResourceType, Integer> resources = mainController.getPlayerResourceCounts(activePlayer);

        int oreCount = resources.getOrDefault(ResourceType.BIJIH, 0);
        int grainCount = resources.getOrDefault(ResourceType.GANDUM, 0);
        int bananaCount = resources.getOrDefault(ResourceType.BANANA, 0);

        if (oreCount >= 1 && grainCount >= 1 && bananaCount >= 1) {
            statusLabel.setText("Do you really want to buy development card?");
            statusLabel.setStyle("-fx-text-fill: #2c3e50;");
            confirmButton.setDisable(false);
        } else {
            statusLabel.setText("Insufficient resource! You need 1 Ore, 1 Wheat, and 1 Banana");
            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            confirmButton.setDisable(true);
        }
    }

    @FXML
    private void handleConfirmBuy(ActionEvent event) {
        if (mainController == null) {
            return;
        }
        ExperimentCard card = mainController.buyExperimentCard();
        if (card != null) {
            mainController.closeDialog();
        } else {
            statusLabel.setText("System error. Can't buy development card.");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}