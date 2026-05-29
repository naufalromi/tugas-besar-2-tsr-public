package catan.dialog;

import catan.controller.MainGameController;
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

    private MainGameController mainController;
    private DiceRoll currentRoll;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleRoll(ActionEvent event) {
        if (mainController == null) {
            return;
        }

        currentRoll = mainController.rollDice();
        dice1Label.setText(String.valueOf(currentRoll.getFirstDie()));
        dice2Label.setText(String.valueOf(currentRoll.getSecondDie()));

        rollButton.setVisible(false);
        continueButton.setVisible(true);
    }

    @FXML
    private void handleContinue(ActionEvent event) {
        if (mainController != null) {
            mainController.applyDiceRoll(currentRoll);
            mainController.closeDialog();
        }
    }
}
