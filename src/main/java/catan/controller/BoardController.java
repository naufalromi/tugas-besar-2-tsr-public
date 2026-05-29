package catan.controller;

import catan.model.graph.Board;
import catan.model.graph.Tile;
import catan.model.value.TerrainType;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.util.ArrayList;
import java.util.List;

public class BoardController {

    @FXML private ScrollPane boardScrollPane;
    @FXML private Pane gameBoardPane;

    private MainGameController mainController;
    private final double HEX_SIZE = 50.0;

    private List<Point2D> nodePositions = new ArrayList<>();
    private List<Circle> drawnNodes = new ArrayList<>();
    private List<Line> drawnEdges = new ArrayList<>();
    private int nextNodeId;
    private int nextEdgeId;

    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    public void renderBoard(Board board) {
        gameBoardPane.getChildren().clear();
        nodePositions.clear();
        drawnEdges.clear();
        drawnNodes.clear();
        nextNodeId = 0;
        nextEdgeId = 0;

        double offsetX = 0.0;
        double offsetY = 0.0;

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

    private StackPane createTileUI(Tile tileData) {
        StackPane tileContainer = new StackPane();
        tileContainer.setPrefSize(Math.sqrt(3) * HEX_SIZE, 2 * HEX_SIZE);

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

    private void drawNodes() {
        for (Point2D point : nodePositions) {
            if (!isNodeAlreadyDrawn(point)) {
                Circle node = new Circle(point.getX(), point.getY(), 5);
                node.getStyleClass().add("node-point");

                final int id = nextNodeId;
                node.setOnMouseClicked(event -> {
                    if (mainController != null) mainController.handleNodeClicked(id);
                });

                gameBoardPane.getChildren().add(node);
                drawnNodes.add(node);
                nextNodeId++;
            }
        }
    }

    private boolean isNodeAlreadyDrawn(Point2D newPoint) {
        for (Circle existingNode : drawnNodes) {
            double dx = existingNode.getCenterX() - newPoint.getX();
            double dy = existingNode.getCenterY() - newPoint.getY();
            if (Math.sqrt(dx * dx + dy * dy) < 1.0) return true;
        }
        return false;
    }

    private void drawEdges(double[] xPoints, double[] yPoints) {
        for (int i = 0; i < 6; i++) {
            int next = (i + 1) % 6;
            double x1 = xPoints[i], y1 = yPoints[i];
            double x2 = xPoints[next], y2 = yPoints[next];
            Point2D midPoint = new Point2D((x1 + x2) / 2, (y1 + y2) / 2);

            if (!isEdgeAlreadyDrawn(midPoint)) {
                Line edge = new Line(x1, y1, x2, y2);
                edge.getStyleClass().add("edge-line");
                edge.setPickOnBounds(true);

                final int id = nextEdgeId;
                edge.setOnMouseClicked(event -> {
                    if (mainController != null) mainController.handleEdgeClicked(id);
                });

                gameBoardPane.getChildren().add(edge);
                drawnEdges.add(edge);
                nextEdgeId++;
            }
        }
    }

    private boolean isEdgeAlreadyDrawn(Point2D midPoint) {
        for (Line existingEdge : drawnEdges) {
            double exMidX = (existingEdge.getStartX() + existingEdge.getEndX()) / 2;
            double exMidY = (existingEdge.getStartY() + existingEdge.getEndY()) / 2;
            double dx = exMidX - midPoint.getX();
            double dy = exMidY - midPoint.getY();
            if (Math.sqrt(dx * dx + dy * dy) < 1.0) return true;
        }
        return false;
    }
}
