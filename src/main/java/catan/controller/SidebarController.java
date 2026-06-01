package catan.controller;

import catan.api.Player;
import catan.model.state.GameStateImpl;
import catan.engine.observer.GameStateObserver;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class SidebarController implements GameStateObserver {

    @FXML private VBox sidebarContainer;
    @FXML private VBox playerStatusContainer;
    @FXML private VBox logContainer;

    public void refreshSidebar(GameStateImpl gameState) {
        playerStatusContainer.getChildren().clear();

        List<Player> players = gameState.getAllPlayers();
        int currentPlayerIndex = gameState.getCurrentPlayerIndex();
        Player longestRoadHolder = gameState.getLongestRoadHolder();
        Player largestArmyHolder = gameState.getLargestArmyHolder();

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            boolean isActive = (i == currentPlayerIndex);
            boolean isLongestRoad = p.equals(longestRoadHolder);
            boolean isLargestArmy = p.equals(largestArmyHolder);

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/components/PlayerCard.fxml"));
                VBox playerCardNode = loader.load();

                PlayerCardController cardController = loader.getController();
                cardController.setPlayerData(p, isActive, isLongestRoad, isLargestArmy);

                playerStatusContainer.getChildren().add(playerCardNode);

            } catch (IOException e) {
                System.err.println("Gagal memuat PlayerCard.fxml: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onGameStateChanged(GameStateImpl gameState) {
        if (gameState != null) {
            refreshSidebar(gameState);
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