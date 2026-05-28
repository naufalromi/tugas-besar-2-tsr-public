package catan.dialog;

import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

public class SetDiceController implements DialogController {

    @FXML private Spinner<Integer> dice1Spinner;
    @FXML private Spinner<Integer> dice2Spinner;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // Nilai min, max, dan initial diatur di FXML, tapi Factory wajib di-set agar Spinner bekerja
        dice1Spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 3));
        dice2Spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 6, 4));
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleApply(ActionEvent event) {
        int d1 = dice1Spinner.getValue();
        int d2 = dice2Spinner.getValue();

        System.out.println("Set Dadu Manual: " + d1 + " + " + d2 + " = " + (d1 + d2));
        // TODO: Kirim hasil paksaan (Set Dice) ke MainGameController/GameEngine

        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}