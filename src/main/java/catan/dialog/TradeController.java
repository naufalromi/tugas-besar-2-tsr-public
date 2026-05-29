package catan.dialog;

import catan.controller.MainGameController;
import catan.model.value.ResourceType;
import catan.model.value.TradeOffer;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

import java.util.EnumMap;
import java.util.Map;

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
        String[] resources = {"KAYU", "BATA", "GANDUM", "BIJIH", "PISANG"};
        giveResourceCombo.setItems(FXCollections.observableArrayList(resources));
        getResourceCombo.setItems(FXCollections.observableArrayList(resources));
        giveAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 4));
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
        ResourceType giveRes = parseResource(giveResourceCombo.getValue());
        int giveAmount = giveAmountSpinner.getValue();

        ResourceType getRes = parseResource(getResourceCombo.getValue());
        int getAmount = getAmountSpinner.getValue();

        if (giveRes == null || getRes == null || giveAmount <= 0 || getAmount <= 0) {
            tradeRatioLabel.setText("Pilih resource dan jumlah yang valid.");
            return;
        }

        if (mainController != null) {
            Map<ResourceType, Integer> offeredResources = new EnumMap<>(ResourceType.class);
            Map<ResourceType, Integer> requestedResources = new EnumMap<>(ResourceType.class);
            offeredResources.put(giveRes, giveAmount);
            requestedResources.put(getRes, getAmount);

            TradeOffer offer = new TradeOffer(
                    mainController.getCurrentPlayer(),
                    null,
                    offeredResources,
                    requestedResources
            );
            if (mainController.executeTrade(offer)) {
                mainController.closeDialog();
            } else {
                tradeRatioLabel.setText("Pertukaran gagal. Cek resource dan rasio 4:1.");
            }
        }
    }

    private ResourceType parseResource(String value) {
        if (value == null) {
            return null;
        }

        return switch (value) {
            case "KAYU" -> ResourceType.KAYU;
            case "BATA" -> ResourceType.BATUBATA;
            case "GANDUM" -> ResourceType.GANDUM;
            case "BIJIH" -> ResourceType.BIJIH;
            case "PISANG" -> ResourceType.BANANA;
            default -> null;
        };
    }
}