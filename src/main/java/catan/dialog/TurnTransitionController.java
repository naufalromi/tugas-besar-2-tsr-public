package catan.dialog;

import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class TurnTransitionController implements DialogController {

    @FXML private Circle playerColorIndicator;
    @FXML private Label nextPlayerNameLabel;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    public void setupNextPlayer(String playerName, String hexColor) {
        nextPlayerNameLabel.setText(playerName);
        playerColorIndicator.setFill(Color.web(hexColor));
    }

    @FXML
    private void handleStartTurn(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
            // TODO: (Opsional) Trigger reset timer atau ubah state menjadi "MAIN_PHASE" di sini
        }
    }
}