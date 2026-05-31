package catan.controller;

import catan.model.graph.Board;
import catan.model.graph.Edge;
import catan.model.graph.Node;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardController {

    @FXML private ScrollPane boardScrollPane;
    @FXML private Pane gameBoardPane;

    private MainGameController mainController;
    private final double HEX_SIZE = 50.0;

    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    public void renderBoard(Board board) {
        gameBoardPane.getChildren().clear();
        Map<Node, Point2D> nodePositions = new HashMap<>();

        double offsetX = 0.0;
        double offsetY = 0.0;

        List<Tile> tiles = board.getTiles();
        for (int i = 0; i < tiles.size(); i++) {
            renderTile(tiles.get(i), i, offsetX, offsetY);
        }

        for (Tile tileData : tiles) {
            cacheNodePositions(tileData, offsetX, offsetY, nodePositions);
        }

        drawEdges(board.getEdges(), nodePositions);
        drawNodes(board.getNodes(), nodePositions);
    }

    private void renderTile(Tile tileData, int tileId, double offsetX, double offsetY) {
        StackPane hexUI = createTileUI(tileData);
        hexUI.setOnMouseClicked(event -> {
            if (mainController != null) mainController.handleTileClicked(tileId);
        });
        double x = getTileX(tileData, offsetX);
        double y = getTileY(tileData, offsetY);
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

    private void cacheNodePositions(Tile tileData, double offsetX, double offsetY, Map<Node, Point2D> nodePositions) {
        Point2D[] cornerPoints = getTileCornerPoints(tileData, offsetX, offsetY);
        List<Node> cornerNodes = tileData.getCornerNodes();

        for (int i = 0; i < cornerNodes.size() && i < cornerPoints.length; i++) {
            nodePositions.putIfAbsent(cornerNodes.get(i), cornerPoints[i]);
        }
    }

    private Point2D[] getTileCornerPoints(Tile tileData, double offsetX, double offsetY) {
        double w = Math.sqrt(3) * HEX_SIZE;
        double h = 2 * HEX_SIZE;
        double x = getTileX(tileData, offsetX);
        double y = getTileY(tileData, offsetY);
        double centerX = x + (w / 2);
        double centerY = y + (h / 2);

        Point2D[] cornerPoints = new Point2D[6];
        for (int i = 0; i < cornerPoints.length; i++) {
            double angleDeg = 60 * i - 30;
            double angleRad = Math.toRadians(angleDeg);
            double cornerX = centerX + HEX_SIZE * Math.cos(angleRad);
            double cornerY = centerY + HEX_SIZE * Math.sin(angleRad);
            cornerPoints[i] = new Point2D(cornerX, cornerY);
        }
        return cornerPoints;
    }

    private double getTileX(Tile tileData, double offsetX) {
        double w = Math.sqrt(3) * HEX_SIZE;
        return w * (tileData.getCol() + (tileData.getRow() % 2 == 0 ? 0 : 0.5)) + offsetX;
    }

    private double getTileY(Tile tileData, double offsetY) {
        double h = 2 * HEX_SIZE;
        return (h * 0.75) * tileData.getRow() + offsetY;
    }

    private void drawNodes(List<Node> nodes, Map<Node, Point2D> nodePositions) {
        for (int i = 0; i < nodes.size(); i++) {
            Point2D point = nodePositions.get(nodes.get(i));
            if (point == null) {
                continue;
            }

            Circle node = new Circle(point.getX(), point.getY(), 5);
            node.getStyleClass().add("node-point");
            applyBuildingColor(node, nodes.get(i));

            final int id = i;
            node.setOnMouseClicked(event -> {
                if (mainController != null) mainController.handleNodeClicked(id);
            });

            gameBoardPane.getChildren().add(node);
        }
    }

    private void applyBuildingColor(Circle nodeCircle, Node nodeData) {
        if (!nodeData.hasBuilding()) {
            return;
        }

        String ownerColor = nodeData.getBuilding().getOwner().getColor();
        if (ownerColor == null || ownerColor.isBlank()) {
            return;
        }

        nodeCircle.setStyle("-fx-fill: " + ownerColor + "; -fx-stroke: white; -fx-stroke-width: 2px;");
    }

    private void drawEdges(List<Edge> edges, Map<Node, Point2D> nodePositions) {
        for (int i = 0; i < edges.size(); i++) {
            Edge edgeData = edges.get(i);
            Point2D start = nodePositions.get(edgeData.getStartNode());
            Point2D end = nodePositions.get(edgeData.getEndNode());
            if (start == null || end == null) {
                continue;
            }

            Line edge = new Line(start.getX(), start.getY(), end.getX(), end.getY());
            edge.getStyleClass().add("edge-line");
            edge.setPickOnBounds(true);

            final int id = i;
            edge.setOnMouseClicked(event -> {
                if (mainController != null) mainController.handleEdgeClicked(id);
            });

            gameBoardPane.getChildren().add(edge);
        }
    }
}
