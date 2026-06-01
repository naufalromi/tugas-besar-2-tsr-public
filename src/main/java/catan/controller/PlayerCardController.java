package catan.controller;

import catan.api.Player;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PlayerCardController {

    @FXML private VBox cardContainer;
    @FXML private Label activeTag;
    @FXML private Circle colorInd;
    @FXML private Label nameLabel;
    @FXML private Label vpBadge;
    @FXML private Label statsLabel;
    @FXML private HBox badgesBox;
    @FXML private Label roadBadge;
    @FXML private Label armyBadge;

    public void setPlayerData(Player p, boolean isActive, boolean isLongestRoad, boolean isLargestArmy) {
        colorInd.setFill(Color.web(p.getColor()));
        nameLabel.setText(p.getName());
        vpBadge.setText(p.getVictoryPoint() + " VP");
        statsLabel.setText("PIPE: " + p.getPipesCount() + "/15   RES: " + p.getAllResourceCount());

        if (isActive) {
            cardContainer.getStyleClass().add("player-card-active");

            Color pColor = Color.web(p.getColor());
            int r = (int) (pColor.getRed() * 255);
            int g = (int) (pColor.getGreen() * 255);
            int b = (int) (pColor.getBlue() * 255);
            String shadowColor = String.format("rgba(%d, %d, %d, 0.3)", r, g, b);

            String dynamicStyle = String.format(
                    "-fx-border-color: %s; -fx-effect: dropshadow(three-pass-box, %s, 15, 0, 0, 0);",
                    p.getColor(), shadowColor
            );
            cardContainer.setStyle(dynamicStyle);

            activeTag.setStyle("-fx-text-fill: " + p.getColor() + ";");

            activeTag.setVisible(true);
            activeTag.setManaged(true);
        } else {
            cardContainer.setOpacity(0.6);
            cardContainer.setStyle("");
        }

        boolean hasAnyBadge = isLongestRoad || isLargestArmy;
        if (hasAnyBadge) {
            badgesBox.setVisible(true);
            badgesBox.setManaged(true);

            if (isLongestRoad) {
                roadBadge.setVisible(true);
                roadBadge.setManaged(true);
            }
            if (isLargestArmy) {
                armyBadge.setVisible(true);
                armyBadge.setManaged(true);
            }
        }
    }
}