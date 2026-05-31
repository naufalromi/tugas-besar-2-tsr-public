package catan.dialog;

import catan.engine.GameEngine;
import catan.model.value.DiceRoll;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class RollDiceController implements DialogController {

    @FXML private Label dice1Label;
    @FXML private Label dice2Label;
    @FXML private Button rollButton;
    @FXML private Button continueButton;

    private GameEngine gameEngine;
    private DiceRoll currentRoll;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @FXML
    private void handleRoll(ActionEvent event) {
        if (gameEngine == null) {
            return;
        }

        currentRoll = gameEngine.rollDice();
        if (currentRoll == null) {
            return;
        }

        dice1Label.setText(String.valueOf(currentRoll.getFirstDie()));
        dice2Label.setText(String.valueOf(currentRoll.getSecondDie()));

        rollButton.setVisible(false);
        continueButton.setVisible(true);
    }

    @FXML
    private void handleContinue(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.applyDiceRoll(currentRoll);
            gameEngine.closeDialog();
        }
    }
}
