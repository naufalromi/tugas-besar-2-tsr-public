package catan.dialog;

import catan.api.Player;
import catan.controller.MainGameController;
import catan.model.value.ResourceType;
import catan.model.value.TradeOffer;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Map;

public class TradeController implements DialogController {

    @FXML private ComboBox<ResourceType> giveResourceCombo;
    @FXML private Spinner<Integer> giveAmountSpinner;
    @FXML private ComboBox<ResourceType> getResourceCombo;
    @FXML private Spinner<Integer> getAmountSpinner;
    @FXML private Label tradeRatioLabel;

    @FXML private Label playerTradeStatusLabel;
    @FXML private Label activePlayerLabel;
    @FXML private Label responderLabel;
    @FXML private Label pendingOfferLabel;
    @FXML private Label targetResourceLabel;
    @FXML private ComboBox<ResourceType> playerGiveResourceCombo;
    @FXML private Spinner<Integer> playerGiveAmountSpinner;
    @FXML private ComboBox<ResourceType> playerGetResourceCombo;
    @FXML private Spinner<Integer> playerGetAmountSpinner;
    @FXML private ComboBox<Player> targetPlayerCombo;
    @FXML private Button startPlayerTradeButton;
    @FXML private Button acceptOfferButton;
    @FXML private Button rejectOfferButton;
    @FXML private Button counterOfferButton;

    private MainGameController mainController;
    private TradeOffer pendingOffer;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
        refreshBankTradeRatioLabel();
        refreshPlayerTradeState();
    }

    @FXML
    public void initialize() {
        populateResourceCombos();

        giveAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 4));
        getAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 1));

        playerGiveAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 1));
        playerGetAmountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 1));

        targetPlayerCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Player player) {
                return player == null ? "" : player.getName();
            }

            @Override
            public Player fromString(String value) {
                return null;
            }
        });

        playerGetResourceCombo.valueProperty().addListener((obs, oldValue, newValue) -> refreshInitialTargets());
        playerGetAmountSpinner.valueProperty().addListener((obs, oldValue, newValue) -> refreshInitialTargets());
        targetPlayerCombo.valueProperty().addListener((obs, oldValue, newValue) -> updateSelectedTargetResources());
        giveResourceCombo.valueProperty().addListener((obs, oldValue, newValue) -> refreshBankTradeRatioLabel());

        refreshBankTradeRatioLabel();
        refreshPlayerTradeState();
    }

    private void populateResourceCombos() {
        if (giveResourceCombo == null) {
            return;
        }

        giveResourceCombo.setItems(FXCollections.observableArrayList(ResourceType.values()));
        getResourceCombo.setItems(FXCollections.observableArrayList(ResourceType.values()));
        playerGiveResourceCombo.setItems(FXCollections.observableArrayList(ResourceType.values()));
        playerGetResourceCombo.setItems(FXCollections.observableArrayList(ResourceType.values()));

        StringConverter<ResourceType> converter = new StringConverter<>() {
            @Override
            public String toString(ResourceType type) {
                return type == null ? "" : displayResource(type);
            }

            @Override
            public ResourceType fromString(String value) {
                return null;
            }
        };

        giveResourceCombo.setConverter(converter);
        getResourceCombo.setConverter(converter);
        playerGiveResourceCombo.setConverter(converter);
        playerGetResourceCombo.setConverter(converter);
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleTrade(ActionEvent event) {
        ResourceType giveRes = giveResourceCombo.getValue();
        int giveAmount = giveAmountSpinner.getValue();

        ResourceType getRes = getResourceCombo.getValue();
        int getAmount = getAmountSpinner.getValue();

        if (giveRes == null || getRes == null || giveAmount <= 0 || getAmount <= 0) {
            tradeRatioLabel.setText("Pilih resource dan jumlah yang valid.");
            return;
        }

        if (mainController != null) {
            TradeOffer offer = mainController.createBankTradeOffer(giveRes, giveAmount, getRes, getAmount);
            if (mainController.executeTrade(offer)) {
                mainController.closeDialog();
            } else {
                tradeRatioLabel.setText("Pertukaran gagal. Cek resource dan rasio "
                        + formatRatios(mainController.getBankTradeRatios(giveRes)) + ".");
            }
        }
    }

    private void refreshBankTradeRatioLabel() {
        if (tradeRatioLabel == null) {
            return;
        }

        ResourceType offeredResource = giveResourceCombo == null ? null : giveResourceCombo.getValue();
        if (mainController == null || offeredResource == null) {
            tradeRatioLabel.setText("Rasio saat ini: 4:1 (Bank)");
            return;
        }

        List<Integer> ratios = mainController.getBankTradeRatios(offeredResource);
        String source = ratios.size() == 1 ? "Bank" : "Bank/Harbor";
        tradeRatioLabel.setText("Rasio valid: " + formatRatios(ratios) + " (" + source + ")");
    }

    @FXML
    private void handleStartPlayerTrade(ActionEvent event) {
        if (!canUsePlayerTrade()) {
            return;
        }

        Player source = mainController.getCurrentPlayer();
        Player target = targetPlayerCombo.getValue();
        TradeOffer offer = createPlayerOffer(source, target);
        if (offer == null) {
            return;
        }

        pendingOffer = offer;
        playerTradeStatusLabel.setText("Penawaran dikirim ke " + target.getName() + ".");
        refreshPlayerTradeState();
    }

    @FXML
    private void handleAcceptOffer(ActionEvent event) {
        if (pendingOffer == null || mainController == null) {
            return;
        }

        if (mainController.executeTrade(pendingOffer)) {
            mainController.log(pendingOffer.getTargetPlayer().getName()
                    + " menerima barter dari " + pendingOffer.getSourcePlayer().getName() + ".");
            mainController.closeDialog();
        } else {
            playerTradeStatusLabel.setText("Pertukaran gagal. Cek resource terbaru setiap pemain.");
        }
    }

    @FXML
    private void handleRejectOffer(ActionEvent event) {
        if (pendingOffer != null && mainController != null) {
            mainController.log(pendingOffer.getTargetPlayer().getName()
                    + " menolak barter dari " + pendingOffer.getSourcePlayer().getName() + ".");
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleCounterOffer(ActionEvent event) {
        if (!canUsePlayerTrade() || pendingOffer == null) {
            return;
        }

        Player source = pendingOffer.getTargetPlayer();
        Player target = pendingOffer.getSourcePlayer();
        TradeOffer counterOffer = createPlayerOffer(source, target);
        if (counterOffer == null) {
            return;
        }

        pendingOffer = counterOffer;
        playerTradeStatusLabel.setText("Counter-offer dikirim ke " + target.getName() + ".");
        refreshPlayerTradeState();
    }

    private TradeOffer createPlayerOffer(Player source, Player target) {
        ResourceType giveRes = playerGiveResourceCombo.getValue();
        int giveAmount = playerGiveAmountSpinner.getValue();
        ResourceType getRes = playerGetResourceCombo.getValue();
        int getAmount = playerGetAmountSpinner.getValue();

        if (source == null || target == null) {
            playerTradeStatusLabel.setText("Pilih target transaksi yang valid.");
            return null;
        }
        if (giveRes == null || getRes == null || giveAmount <= 0 || getAmount <= 0) {
            playerTradeStatusLabel.setText("Pilih resource dan jumlah dari kedua pihak.");
            return null;
        }

        try {
            return mainController.createPlayerTradeOffer(source, target, giveRes, giveAmount, getRes, getAmount);
        } catch (IllegalArgumentException exception) {
            playerTradeStatusLabel.setText(exception.getMessage());
            return null;
        }
    }

    private void refreshPlayerTradeState() {
        if (playerTradeStatusLabel == null) {
            return;
        }

        boolean canUsePlayerTrade = mainController != null && mainController.canUsePlayerTrade();
        setPlayerTradeControlsDisabled(!canUsePlayerTrade);
        if (!canUsePlayerTrade) {
            activePlayerLabel.setText("Trade antar pemain belum tersedia.");
            responderLabel.setText("Hanya bisa dilakukan setelah lempar dadu.");
            pendingOfferLabel.setText("-");
            targetResourceLabel.setText("Resource target: -");
            playerTradeStatusLabel.setText("Trade antar pemain hanya bisa dilakukan pada fase 2 giliran.");
            targetPlayerCombo.setItems(FXCollections.observableArrayList());
            return;
        }

        Player activePlayer = mainController.getCurrentPlayer();
        activePlayerLabel.setText("Pemain aktif: " + activePlayer.getName());

        boolean hasPendingOffer = pendingOffer != null;
        targetPlayerCombo.setDisable(hasPendingOffer);
        startPlayerTradeButton.setVisible(!hasPendingOffer);
        startPlayerTradeButton.setManaged(!hasPendingOffer);
        acceptOfferButton.setVisible(hasPendingOffer);
        acceptOfferButton.setManaged(hasPendingOffer);
        rejectOfferButton.setVisible(hasPendingOffer);
        rejectOfferButton.setManaged(hasPendingOffer);
        counterOfferButton.setVisible(hasPendingOffer);
        counterOfferButton.setManaged(hasPendingOffer);

        if (hasPendingOffer) {
            Player responder = pendingOffer.getTargetPlayer();
            responderLabel.setText("Menunggu jawaban: " + responder.getName());
            pendingOfferLabel.setText(describeOffer(pendingOffer));
            targetResourceLabel.setText(describePlayerResources(responder));
            playerGiveResourceCombo.setValue(null);
            playerGetResourceCombo.setValue(null);
            playerGiveAmountSpinner.getValueFactory().setValue(1);
            playerGetAmountSpinner.getValueFactory().setValue(1);
        } else {
            responderLabel.setText("Pilih target dari pemain yang punya resource diminta.");
            pendingOfferLabel.setText("Belum ada penawaran.");
            updateSelectedTargetResources();
            refreshInitialTargets();
        }
    }

    private void setPlayerTradeControlsDisabled(boolean disabled) {
        playerGiveResourceCombo.setDisable(disabled);
        playerGiveAmountSpinner.setDisable(disabled);
        playerGetResourceCombo.setDisable(disabled);
        playerGetAmountSpinner.setDisable(disabled);
        targetPlayerCombo.setDisable(disabled);
        startPlayerTradeButton.setDisable(disabled);
        acceptOfferButton.setDisable(disabled);
        rejectOfferButton.setDisable(disabled);
        counterOfferButton.setDisable(disabled);
    }

    private void refreshInitialTargets() {
        if (mainController == null || targetPlayerCombo == null || pendingOffer != null) {
            return;
        }

        ResourceType requestedType = playerGetResourceCombo.getValue();
        int requestedAmount = playerGetAmountSpinner.getValue();
        if (requestedType == null || requestedAmount <= 0) {
            targetPlayerCombo.setItems(FXCollections.observableArrayList());
            updateSelectedTargetResources();
            return;
        }

        List<Player> targets = mainController.getPlayerTradeTargets(requestedType, requestedAmount);
        targetPlayerCombo.setItems(FXCollections.observableArrayList(targets));
        if (!targets.isEmpty()) {
            targetPlayerCombo.getSelectionModel().selectFirst();
        }
        updateSelectedTargetResources();
    }

    private void updateSelectedTargetResources() {
        if (targetResourceLabel == null || pendingOffer != null) {
            return;
        }

        Player selectedTarget = targetPlayerCombo.getValue();
        if (selectedTarget == null) {
            targetResourceLabel.setText("Resource target: -");
            return;
        }

        targetResourceLabel.setText(describePlayerResources(selectedTarget));
    }

    private boolean canUsePlayerTrade() {
        if (mainController == null || !mainController.canUsePlayerTrade()) {
            playerTradeStatusLabel.setText("Trade antar pemain hanya bisa dilakukan setelah lempar dadu.");
            return false;
        }
        return true;
    }

    private String describeOffer(TradeOffer offer) {
        return offer.getSourcePlayer().getName()
                + " memberi " + describeResources(offer.getOfferedResources())
                + " untuk " + describeResources(offer.getRequestedResources())
                + " dari " + offer.getTargetPlayer().getName() + ".";
    }

    private String describeResources(Map<ResourceType, Integer> resources) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (!builder.isEmpty()) {
                builder.append(", ");
            }
            builder.append(entry.getValue()).append(" ").append(displayResource(entry.getKey()));
        }
        return builder.toString();
    }

    private String describePlayerResources(Player player) {
        Map<ResourceType, Integer> counts = mainController.getPlayerResourceCounts(player);
        StringBuilder builder = new StringBuilder("Resource ");
        builder.append(player.getName()).append(": ");

        int index = 0;
        for (Map.Entry<ResourceType, Integer> entry : counts.entrySet()) {
            if (index > 0) {
                builder.append(", ");
            }
            builder.append(displayResource(entry.getKey())).append("=").append(entry.getValue());
            index++;
        }

        return builder.toString();
    }

    private String displayResource(ResourceType type) {
        return switch (type) {
            case KAYU -> "KAYU";
            case BATUBATA -> "BATA";
            case GANDUM -> "GANDUM";
            case BIJIH -> "BIJIH";
            case BANANA -> "PISANG";
        };
    }

    private String formatRatios(List<Integer> ratios) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < ratios.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(ratios.get(i)).append(":1");
        }
        return builder.toString();
    }

}
