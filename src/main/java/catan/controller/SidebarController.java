package catan.controller;

import catan.api.Player;
import catan.model.state.GameStateImpl;
import catan.engine.observer.GameStateObserver;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.List;

public class SidebarController implements GameStateObserver {

    @FXML private VBox sidebarContainer;
    @FXML private VBox playerStatusContainer;
    @FXML private VBox logContainer;

    public void refreshSidebar(List<Player> players, int currentPlayerIndex) {
        playerStatusContainer.getChildren().clear();

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            VBox card = new VBox(8);
            card.getStyleClass().add("player-card");

            if (i == currentPlayerIndex) {
                card.getStyleClass().add("player-card-active");
                Label activeTag = new Label("• ACTIVE");
                activeTag.getStyleClass().add("active-tag");
                card.getChildren().add(activeTag);
            } else {
                card.setOpacity(0.6);
            }

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);
            Circle colorInd = new Circle(6, Color.web(p.getColor()));

            Label nameLabel = new Label(p.getName());
            nameLabel.getStyleClass().add("player-name-label");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label vpBadge = new Label(p.getVictoryPoint() + " VP");
            vpBadge.getStyleClass().add("vp-badge");

            header.getChildren().addAll(colorInd, nameLabel, spacer, vpBadge);

            Label stats = new Label("PIPE: " + p.getPipesCount() + "/15   RES: " + p.getAllResourceCount());
            stats.getStyleClass().add("player-stats-label");

            card.getChildren().addAll(header, stats);
            playerStatusContainer.getChildren().add(card);
        }
    }

    @Override
    public void onGameStateChanged(GameStateImpl gameState) {
        if (gameState != null) {
            refreshSidebar(gameState.getAllPlayers(), gameState.getCurrentPlayerIndex());
        }
    }

    public void log(String message) {
        Label entry = new Label("• " + message);
        entry.getStyleClass().add("log-entry");
        entry.setWrapText(true);
        entry.setMaxWidth(250);

        logContainer.getChildren().add(0, entry);

        if (logContainer.getChildren().size() > 20) {
            logContainer.getChildren().remove(logContainer.getChildren().size() - 1);
        }
    }
}