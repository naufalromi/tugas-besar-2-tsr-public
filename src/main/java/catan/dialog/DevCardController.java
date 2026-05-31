package catan.dialog;

import catan.api.ExperimentCard;
import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;

public class DevCardController implements DialogController {

    @FXML private FlowPane cardsContainer;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
        renderCards();
    }

    @FXML
    public void initialize() {
        cardsContainer.getChildren().clear();
    }

    @FXML
    private void handleBuyCard(ActionEvent event) {
        if (mainController != null) {
            mainController.showDialog("dialogs/BuyDevCardDialog.fxml");
            renderCards();
        }
    }

    @FXML
    private void handleClose(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    private void renderCards() {
        if (cardsContainer == null) {
            return;
        }

        cardsContainer.getChildren().clear();
        if (mainController == null || mainController.getCurrentPlayer().getCards().isEmpty()) {
            Label emptyLabel = new Label("Belum ada kartu.");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            cardsContainer.getChildren().add(emptyLabel);
            return;
        }

        for (int i = 0; i < mainController.getCurrentPlayer().getCards().size(); i++) {
            ExperimentCard card = mainController.getCurrentPlayer().getCards().get(i);
            Button cardButton = new Button(cardName(card));
            cardButton.setStyle("-fx-background-color: #f1e3b5; -fx-font-weight: bold;");

            String description = cardDescription(card);
            if (!description.isBlank()) {
                cardButton.setTooltip(new Tooltip(description));
            }

            int cardIndex = i;
            cardButton.setOnAction(event -> {
                mainController.playExperimentCard(cardIndex);
                renderCards();
            });
            cardsContainer.getChildren().add(cardButton);
        }
    }

    private String cardName(ExperimentCard card) {
        if (card == null || card.getCardName() == null || card.getCardName().isBlank()) {
            return "Kartu";
        }
        return card.getCardName();
    }

    private String cardDescription(ExperimentCard card) {
        if (card == null || card.getDescription() == null) {
            return "";
        }
        return card.getDescription();
    }
}
