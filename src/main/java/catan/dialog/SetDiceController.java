package catan.dialog;

import catan.engine.GameEngine;
import catan.model.value.DiceRoll;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

public class SetDiceController implements DialogController {

    @FXML private Spinner<Integer> dice1Spinner;
    @FXML private Spinner<Integer> dice2Spinner;

    private GameEngine gameEngine;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @FXML
    public void initialize() {
        dice1Spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 3));
        dice2Spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 4));
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }

    @FXML
    private void handleApply(ActionEvent event) {
        int d1 = dice1Spinner.getValue();
        int d2 = dice2Spinner.getValue();

        if (gameEngine != null) {
            DiceRoll roll = gameEngine.fixedRoll(d1, d2);
            gameEngine.applyDiceRoll(roll);
            gameEngine.closeDialog();
        }
    }
}
