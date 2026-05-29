package catan.dialog;

import catan.api.Player;
import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.List;

public class RobberController implements DialogController {

    @FXML private HBox victimsContainer;
    @FXML private Label noVictimLabel;
    @FXML private Button skipButton;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
        renderVictims();
    }

    @FXML
    public void initialize() {
        victimsContainer.getChildren().clear();
    }

    @FXML
    private void handleStealFromPlayer(MouseEvent event) {
        Object source = event.getSource();
        if (mainController != null && source instanceof VBox card && card.getUserData() instanceof Player victim) {
            mainController.stealFromPlayer(victim);
        }

        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleSkip(ActionEvent event) {
        if (mainController != null) {
            mainController.skipRobberSteal();
        }
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    private void renderVictims() {
        if (victimsContainer == null) {
            return;
        }

        victimsContainer.getChildren().clear();
        List<Player> victims = mainController == null ? List.of() : mainController.getStealablePlayers();
        boolean hasVictims = !victims.isEmpty();

        victimsContainer.setVisible(hasVictims);
        victimsContainer.setManaged(hasVictims);
        noVictimLabel.setVisible(!hasVictims);
        noVictimLabel.setManaged(!hasVictims);
        skipButton.setVisible(!hasVictims);
        skipButton.setManaged(!hasVictims);

        for (Player victim : victims) {
            victimsContainer.getChildren().add(createVictimCard(victim));
        }
    }

    private VBox createVictimCard(Player victim) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setUserData(victim);
        card.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 15; -fx-background-radius: 8; -fx-cursor: hand;");
        card.setOnMouseClicked(this::handleStealFromPlayer);

        Circle colorIndicator = new Circle(15, Color.web(victim.getColor()));
        Label nameLabel = new Label(victim.getName());
        nameLabel.setStyle("-fx-font-weight: bold;");
        Label resourceLabel = new Label(victim.getAllResourceCount() + " Resource");
        resourceLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

        card.getChildren().addAll(colorIndicator, nameLabel, resourceLabel);
        return card;
    }
}
