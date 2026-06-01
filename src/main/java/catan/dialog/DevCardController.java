package catan.dialog;

import catan.api.ExperimentCard;
import catan.api.Player;
import catan.engine.GameEngine;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;

public class DevCardController implements DialogController {

    @FXML private FlowPane cardsContainer;

    private GameEngine gameEngine;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        renderCards();
    }

    @FXML
    public void initialize() {
        cardsContainer.getChildren().clear();
    }

    @FXML
    private void handleBuyCard(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.showDialog("dialogs/BuyDevCardDialog.fxml");
            renderCards();
        }
    }

    @FXML
    private void handleClose(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }

    private void renderCards() {
        if (cardsContainer == null) {
            return;
        }

        cardsContainer.getChildren().clear();
        if (gameEngine == null) {
            return;
        }

        Player currentPlayer = gameEngine.getCurrentPlayer();
        if (currentPlayer.getCards().isEmpty() && currentPlayer.getPlayedCards().isEmpty()) {
            Label emptyLabel = new Label("Belum ada kartu.");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            cardsContainer.getChildren().add(emptyLabel);
            return;
        }

        for (int i = 0; i < currentPlayer.getCards().size(); i++) {
            ExperimentCard card = currentPlayer.getCards().get(i);
            Button cardButton = new Button(cardName(card));
            cardButton.setStyle("-fx-background-color: #f1e3b5; -fx-font-weight: bold;");

            String description = cardDescription(card);
            if (!description.isBlank()) {
                cardButton.setTooltip(new Tooltip(description));
            }

            int cardIndex = i;
            cardButton.setOnAction(event -> {
                gameEngine.playExperimentCard(cardIndex);
                renderCards();
            });
            cardsContainer.getChildren().add(cardButton);
        }

        for (ExperimentCard card : currentPlayer.getPlayedCards()) {
            Button cardButton = new Button(cardName(card) + " (Terpakai)");
            cardButton.setStyle("-fx-background-color: #dddddd; -fx-font-weight: bold; -fx-text-fill: #666666;");
            cardButton.setDisable(true);

            String description = cardDescription(card);
            if (!description.isBlank()) {
                cardButton.setTooltip(new Tooltip(description));
            }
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
