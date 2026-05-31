package catan.controller;

import catan.api.Player;
import catan.model.state.GameStateImpl;
import catan.model.asset.PosPantau;
import catan.model.asset.Laboratorium;
import catan.model.card.VictoryPointCard;
import catan.dialog.DialogController;

import catan.util.SceneManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.List;

public class ResultController implements DialogController {

    @FXML private Label winnerTextLabel;
    @FXML private Label playtimeLabel;
    @FXML private VBox playerTableContainer;
    @FXML private Button viewBoardButton;
    @FXML private Button mainMenuButton;

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    public void setupResult(GameStateImpl gameState, Player winner, String totalPlaytime) {
        winnerTextLabel.setText(winner.getName() + " has founded the Banana Republic!");
        playtimeLabel.setText(totalPlaytime);

        playerTableContainer.getChildren().clear();
        List<Player> players = gameState.getAllPlayers();

        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            boolean isWinner = p.equals(winner);

            int posPantauCount = (int) p.getAssets().stream().filter(a -> a instanceof PosPantau).count();
            int labCount = (int) p.getAssets().stream().filter(a -> a instanceof Laboratorium).count();

            int secretPoints = (int) p.getCards().stream().filter(c -> c instanceof VictoryPointCard).count();

            int specialPoints = 0;
            if (p.equals(gameState.getLongestRoadHolder())) specialPoints += 2;
            if (p.equals(gameState.getLargestArmyHolder())) specialPoints += 2;

            int totalPoints = (posPantauCount * 1) + (labCount * 2) + specialPoints + secretPoints;

            HBox playerRow = createPlayerRow(p, isWinner, posPantauCount, labCount, specialPoints, secretPoints, totalPoints);
            playerTableContainer.getChildren().add(playerRow);

            if (i < players.size() - 1) {
                Line separator = new Line(0, 0, 600, 0);
                separator.setStroke(Color.web("#EEEEEE"));
                playerTableContainer.getChildren().add(separator);
            }
        }
    }

    private HBox createPlayerRow(Player p, boolean isWinner, int posPantau, int lab, int special, int secret, int total) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(0, 20, 0, 20));

        if (isWinner) {
            row.setStyle("-fx-background-color: #FAF4E3;");
            row.setMinHeight(70);
        } else {
            row.setStyle("-fx-background-color: white;");
            row.setMinHeight(60);
        }

        HBox playerBox = new HBox();
        playerBox.setAlignment(Pos.CENTER_LEFT);
        playerBox.setPrefWidth(140);

        if (isWinner) {
            playerBox.setSpacing(8);
            VBox nameBox = new VBox(2);
            nameBox.setAlignment(Pos.CENTER_LEFT);
            Label nameLabel = new Label(p.getName());
            nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #604A1D;");
            Label winnerTag = new Label("(Winner)");
            winnerTag.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #604A1D;");
            nameBox.getChildren().addAll(nameLabel, winnerTag);
            playerBox.getChildren().add( nameBox);
        } else {
            Label nameLabel = new Label(p.getName());
            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #222222;");
            playerBox.getChildren().add(nameLabel);
        }

        Label posPantauLabel = createStatLabel(String.valueOf(posPantau), 90, isWinner);
        Label labLabel = createStatLabel(String.valueOf(lab), 110, isWinner);
        Label specialCardLabel = createStatLabel(String.valueOf(special), 90, isWinner);
        Label secretPointLabel = createStatLabel(String.valueOf(secret), 90, isWinner);
        Label totalLabel = new Label(String.valueOf(total));
        totalLabel.setPrefWidth(80);
        totalLabel.setAlignment(Pos.CENTER_RIGHT);

        if (isWinner) {
            totalLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #604A1D;");
        } else {
            totalLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #222222;");
        }

        row.getChildren().addAll(playerBox, posPantauLabel, labLabel, specialCardLabel, secretPointLabel, totalLabel);
        return row;
    }

    private Label createStatLabel(String text, double width, boolean isWinner) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setAlignment(Pos.CENTER);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (isWinner ? "#333333;" : "#444444;"));
        return label;
    }

    @FXML
    private void handleViewBoard() {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }

    @FXML
    private void handleMainMenu() {
        SceneManager.getInstance().switchScene("MainMenu.fxml");
    }
}