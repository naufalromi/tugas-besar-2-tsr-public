package catan.dialog;

import catan.engine.GameEngine;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class TurnTransitionController implements DialogController {

    @FXML private Circle playerColorIndicator;
    @FXML private Label nextPlayerNameLabel;

    private GameEngine gameEngine;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void setupNextPlayer(String playerName, String hexColor) {
        nextPlayerNameLabel.setText(playerName);
        playerColorIndicator.setFill(Color.web(hexColor));
    }

    @FXML
    private void handleStartTurn(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.startTurn();
            gameEngine.closeDialog();
        }
    }
}
