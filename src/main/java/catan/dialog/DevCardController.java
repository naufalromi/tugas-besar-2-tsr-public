package catan.dialog;

import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;

public class DevCardController implements DialogController {

    @FXML private FlowPane cardsContainer;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // Nanti diisi dengan render kartu yang dimiliki pemain saat ini
        cardsContainer.getChildren().clear();
    }

    @FXML
    private void handleBuyCard(ActionEvent event) {
        System.out.println("Mencoba membeli Development Card baru...");
        // TODO: Panggil mainController untuk validasi resource dan draw kartu
    }

    @FXML
    private void handleClose(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}