package catan.dialog;

import catan.controller.MainGameController;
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

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleRoll(ActionEvent event) {
        // Logika kocok dadu acak
        int d1 = (int)(Math.random() * 6) + 1;
        int d2 = (int)(Math.random() * 6) + 1;

        dice1Label.setText(String.valueOf(d1));
        dice2Label.setText(String.valueOf(d2));

        // TODO: Kirim hasil kocokan ke MainGameController/GameEngine
        System.out.println("Hasil Dadu: " + (d1 + d2));

        // Sembunyikan tombol roll, tampilkan tombol ambil resource
        rollButton.setVisible(false);
        continueButton.setVisible(true);
    }

    @FXML
    private void handleContinue(ActionEvent event) {
        if (mainController != null) {
            // Lanjut ke fase pembagian resource
            mainController.closeDialog();
        }
    }
}