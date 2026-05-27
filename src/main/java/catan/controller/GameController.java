package catan.controller;

import catan.api.*;
import catan.graph.*;
import catan.state.PlayerImpl;
import catan.value.ResourceType;
import catan.value.TerrainType;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import java.util.ArrayList;
import java.util.List;

public class GameController {

    @FXML private Label timerLabel;
    @FXML private Pane gameBoardPane;
    @FXML private VBox playerStatusContainer;
    @FXML private HBox resourceBar;
    @FXML private VBox logContainer;

    private final double HEX_SIZE = 50.0;

    private Board board;
    private List<Point2D> nodePositions = new ArrayList<>();
    private List<Circle> drawnNodes = new ArrayList<>();
    private List<Line> drawnEdges = new ArrayList<>();

    private List<Player> players = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private int secondsRemaining = 90;
    private javafx.animation.Timeline timeline;

    @FXML
    public void initialize() {
        board = new Board();

        players.add(new PlayerImpl("Kebin", "#e74c3c"));
        players.add(new PlayerImpl("Stewart", "#3498db"));
        players.add(new PlayerImpl("Gro", "#2ecc71"));

        renderBoard();
        refreshSidebar();
        updateResourceBar();

        timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1), e -> {
                    secondsRemaining--;
                    updateTimerLabel();
                    if (secondsRemaining <= 0) {
                        handleEndTurn();
                    }
                })
        );
        timeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        timeline.play();
    }

    private void updateTimerLabel() {
        int minutes = secondsRemaining / 60;
        int seconds = secondsRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void renderBoard() {
        gameBoardPane.getChildren().clear();
        nodePositions.clear();
        drawnEdges.clear();

        double offsetX = 100.0;
        double offsetY = 80.0;

        for (Tile tileData : board.getTiles()) {
            renderTile(tileData, offsetX, offsetY);
        }

        for (Tile tileData : board.getTiles()) {
            double w = Math.sqrt(3) * HEX_SIZE;
            double h = 2 * HEX_SIZE;
            double x = w * (tileData.getCol() + (tileData.getRow() % 2 == 0 ? 0 : 0.5)) + offsetX;
            double y = (h * 0.75) * tileData.getRow() + offsetY;

            double centerX = x + (w / 2);
            double centerY = y + (h / 2);

            double[] xPoints = new double[6];
            double[] yPoints = new double[6];

            for (int i = 0; i < 6; i++) {
                double angleDeg = 60 * i - 30;
                double angleRad = Math.toRadians(angleDeg);
                xPoints[i] = centerX + HEX_SIZE * Math.cos(angleRad);
                yPoints[i] = centerY + HEX_SIZE * Math.sin(angleRad);
                nodePositions.add(new Point2D(xPoints[i], yPoints[i]));
            }
            drawEdges(xPoints, yPoints);
        }
        drawNodes();
    }

    private StackPane createTileUI(Tile tileData) {
        StackPane tileContainer = new StackPane();
        double w = Math.sqrt(3) * HEX_SIZE;
        double h = 2 * HEX_SIZE;
        tileContainer.setPrefSize(w, h);

        tileContainer.getStyleClass().add("hex-tile");
        tileContainer.getStyleClass().add(getTerrainCSSClass(tileData.getType()));

        if (tileData.getType() != TerrainType.GURUN) {
            StackPane token = new StackPane();
            token.getStyleClass().add("circle-token");
            token.setMaxSize(30, 30);
            Label numberLabel = new Label(String.valueOf(tileData.getNumber()));
            if (tileData.getNumber() == 6 || tileData.getNumber() == 8) {
                numberLabel.getStyleClass().add("red-token");
            } else {
                numberLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            }
            token.getChildren().add(numberLabel);
            tileContainer.getChildren().add(token);
            StackPane.setAlignment(token, Pos.CENTER);
        }

        if (tileData.getHasNimon()) {
            Label nimonLabel = new Label("\uD83D\uDC7E");
            nimonLabel.setStyle("-fx-font-size: 22px;");
            tileContainer.getChildren().add(nimonLabel);
            StackPane.setAlignment(nimonLabel, Pos.CENTER);
        }

        return tileContainer;
    }

    private String getTerrainCSSClass(TerrainType type) {
        return switch (type) {
            case HUTAN -> "terrain-hutan";
            case BUKIT -> "terrain-bukit";
            case LADANG -> "terrain-ladang";
            case GUNUNG -> "terrain-gunung";
            case KEBUN_PISANG -> "terrain-kebun-pisang";
            case GURUN -> "terrain-gurun";
            case LAUT -> "terrain-laut";
            default -> "";
        };
    }

    private void renderTile(Tile tileData, double offsetX, double offsetY) {
        StackPane hexUI = createTileUI(tileData);
        double w = Math.sqrt(3) * HEX_SIZE;
        double h = 2 * HEX_SIZE;
        double x = w * (tileData.getCol() + (tileData.getRow() % 2 == 0 ? 0 : 0.5)) + offsetX;
        double y = (h * 0.75) * tileData.getRow() + offsetY;
        hexUI.setLayoutX(x);
        hexUI.setLayoutY(y);
        gameBoardPane.getChildren().add(hexUI);
    }

    private void drawNodes() {
        drawnNodes.clear();
        for (Point2D point : nodePositions) {
            if (!isNodeAlreadyDrawn(point)) {
                Circle node = new Circle(point.getX(), point.getY(), 5);
                node.getStyleClass().add("node-point");
                node.setOnMouseClicked(event -> {
                    Player activePlayer = players.get(currentPlayerIndex);
                    node.getStyleClass().clear();
                    node.setStyle("-fx-fill: " + activePlayer.getColor() + "; -fx-stroke: white; -fx-stroke-width: 2;");
                    activePlayer.addVictoryPoint();
                    refreshSidebar();
                    log(activePlayer.getName() + " membangun Pos Pantau!");
                });
                gameBoardPane.getChildren().add(node);
                drawnNodes.add(node);
            }
        }
    }

    private boolean isNodeAlreadyDrawn(Point2D newPoint) {
        for (Circle existingNode : drawnNodes) {
            double dx = existingNode.getCenterX() - newPoint.getX();
            double dy = existingNode.getCenterY() - newPoint.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < 1.0) {
                return true;
            }
        }
        return false;
    }

    private void drawEdges(double[] xPoints, double[] yPoints) {
        for (int i = 0; i < 6; i++) {
            int next = (i + 1) % 6;
            double x1 = xPoints[i];
            double y1 = yPoints[i];
            double x2 = xPoints[next];
            double y2 = yPoints[next];
            Point2D midPoint = new Point2D((x1 + x2) / 2, (y1 + y2) / 2);
            if (!isEdgeAlreadyDrawn(midPoint)) {
                Line edge = new Line(x1, y1, x2, y2);
                edge.getStyleClass().add("edge-line");
                edge.setPickOnBounds(true);
                edge.setOnMouseClicked(event -> {
                    Player activePlayer = players.get(currentPlayerIndex);
                    edge.getStyleClass().remove("edge-line");
                    if (!edge.getStyleClass().contains("active-pipe")) {
                        edge.getStyleClass().add("active-pipe");
                    }
                    edge.setStyle("-fx-stroke: " + activePlayer.getColor() + ";");
                    refreshSidebar();
                    log(activePlayer.getName() + " memasang Pipa baru!");
                });
                gameBoardPane.getChildren().add(edge);
                drawnEdges.add(edge);
            }
        }
    }

    private boolean isEdgeAlreadyDrawn(Point2D midPoint) {
        for (Line existingEdge : drawnEdges) {
            double exMidX = (existingEdge.getStartX() + existingEdge.getEndX()) / 2;
            double exMidY = (existingEdge.getStartY() + existingEdge.getEndY()) / 2;
            double dx = exMidX - midPoint.getX();
            double dy = exMidY - midPoint.getY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < 1.0) return true;
        }
        return false;
    }

    private void updateResourceBar() {
        resourceBar.getChildren().clear();
        resourceBar.setSpacing(15);
        String[] resources = {"WOOD", "BRICK", "WHEAT", "ORE", "BANANA"};
        int[] counts = {4, 2, 7, 1, 3};
        String[] colors = {"#d4e4bc", "#f1e3b5", "#f9f2d1", "#e2e2e2", "#fff9c4"};

        for (int i = 0; i < resources.length; i++) {
            StackPane card = createResourceCard(resources[i], counts[i], colors[i]);
            resourceBar.getChildren().add(card);
        }
    }

    private StackPane createResourceCard(String name, int count, String color) {
        StackPane stack = new StackPane();
        VBox box = new VBox(5);
        box.getStyleClass().add("resource-card");
        box.setStyle("-fx-background-color: " + color + ";");
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;");
        Label icon = new Label("TREE");
        icon.setStyle("-fx-font-size: 20px;");
        box.getChildren().addAll(icon, nameLabel);
        Label badge = new Label(String.valueOf(count));
        badge.getStyleClass().add("resource-badge");
        stack.getChildren().addAll(box, badge);
        return stack;
    }

    private void refreshSidebar() {
        playerStatusContainer.getChildren().clear();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            VBox card = new VBox(8);
            card.getStyleClass().add("player-card");

            if (i == currentPlayerIndex) {
                card.getStyleClass().add("player-card-active");
                Label activeTag = new Label("• ACTIVE");
                activeTag.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 9px;");
                card.getChildren().add(activeTag);
            } else {
                card.setOpacity(0.6);
            }

            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER_LEFT);
            Circle colorInd = new Circle(6, Color.web(p.getColor()));
            Label nameLabel = new Label(p.getName());
            nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label vpBadge = new Label(p.getVictoryPoint() + " VP");
            vpBadge.setStyle("-fx-background-color: #f1e3b5; -fx-padding: 2 8; -fx-background-radius: 5; -fx-font-size: 10px;");

            header.getChildren().addAll(colorInd, nameLabel, spacer, vpBadge);

            Label stats = new Label("PIPE: " + p.getPipesCount() + "/15   RES: " + getTotalResources(p));
            stats.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");

            card.getChildren().addAll(header, stats);
            playerStatusContainer.getChildren().add(card);
        }
    }

    private int getTotalResources(Player p) {
        int total = 0;
        for (ResourceType type : ResourceType.values()) {
            total += p.getResourceCount(type);
        }
        return total;
    }

    private void log(String message) {
        Label entry = new Label("• " + message);
        entry.setStyle("-fx-font-size: 14px; -fx-text-fill: #5d5440; -fx-padding: 2 0;");
        entry.setWrapText(true);
        entry.setMaxWidth(250);
        logContainer.getChildren().add(0, entry);
        if (logContainer.getChildren().size() > 20) {
            logContainer.getChildren().remove(logContainer.getChildren().size() - 1);
        }
        System.out.println("[GAME LOG]: " + message);
    }

    @FXML
    private void handleEndTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        secondsRemaining = 90;
        refreshSidebar();
        log("Sekarang giliran " + players.get(currentPlayerIndex).getName());
        // Ganti ke scene lain pergantian agar card pemain tidak keliatan dengan pemain lain
    }

    @FXML
    private void handleRollDice() {
        // Tambahkan pop up untuk klik roll dice, jangan cuma di log
        int diceValue = (int)(Math.random() * 11) + 2;
        log(players.get(currentPlayerIndex).getName() + " mengocok dadu dan mendapat angka " + diceValue);
    }

    @FXML
    private void handleSetDice() {
        // Pop up untuk isi dadu 1 dan dadu 2
    }

    @FXML
    private void handleShowBuildingCosts() {
        // Pop up untuk informasi building cost
    }

    @FXML
    private void handleTradeMenu() {
        // Pop up untuk handle trade
    }

    @FXML
    private void handleDevCards() {
        // Pop up untuk handle Dev Cards
    }
}