package catan.dialog;

import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

public class RobberController implements DialogController {

    @FXML private HBox victimsContainer;
    @FXML private Label noVictimLabel;
    @FXML private Button skipButton;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // Logika untuk menampilkan noVictimLabel dan skipButton jika victimsContainer kosong
        // victimsContainer.getChildren().clear(); // Hapus data statis FXML nanti
    }

    @FXML
    private void handleStealFromPlayer(MouseEvent event) {
        System.out.println("Mencuri dari pemain yang dipilih!");
        // TODO: Ambil ID pemain yang diklik, lalu proses pencurian via GameEngine
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleSkip(ActionEvent event) {
        System.out.println("Melewati fase pencurian karena tidak ada korban.");
        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}