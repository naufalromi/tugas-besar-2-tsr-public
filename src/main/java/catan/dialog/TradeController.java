package catan.dialog;

import catan.controller.MainGameController;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

public class TradeController implements DialogController {

    @FXML private ComboBox<String> giveResourceCombo;
    @FXML private Spinner<Integer> giveAmountSpinner;
    @FXML private ComboBox<String> getResourceCombo;
    @FXML private Spinner<Integer> getAmountSpinner;
    @FXML private Label tradeRatioLabel;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        // Setup Pilihan Resource
        String[] resources = {"KAYU", "BATA", "GANDUM", "BIJIH", "PISANG"};
        giveResourceCombo.setItems(FXCollections.observableArrayList(resources));
        getResourceCombo.setItems(FXCollections.observableArrayList(resources));

        // Setup Nilai Spinner (Min 0, Max 20, Default 1)
        giveAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 1));
        getAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 1));
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleTrade(ActionEvent event) {
        String giveRes = giveResourceCombo.getValue();
        int giveAmount = giveAmountSpinner.getValue();

        String getRes = getResourceCombo.getValue();
        int getAmount = getAmountSpinner.getValue();

        System.out.println("Tukar " + giveAmount + " " + giveRes + " menjadi " + getAmount + " " + getRes);
        // TODO: Validasi dan eksekusi transaksi lewat GameEngine

        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}