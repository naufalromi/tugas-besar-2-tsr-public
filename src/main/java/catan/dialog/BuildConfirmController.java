package catan.dialog;

import catan.engine.GameEngine;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class BuildConfirmController implements DialogController {

    @FXML private Label messageLabel;
    @FXML private Button confirmButton;

    private GameEngine gameEngine;
    private Runnable onConfirm;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void setup(String assetName, Runnable onConfirm) {
        this.onConfirm = onConfirm;
        if (messageLabel != null) {
            messageLabel.setText("Do you want to build " + assetName + " here?");
        }
        if (confirmButton != null) {
            confirmButton.setText("BUILD " + assetName.toUpperCase());
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }

    @FXML
    private void handleConfirm(ActionEvent event) {
        if (onConfirm != null) {
            onConfirm.run();
        }
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }
}
