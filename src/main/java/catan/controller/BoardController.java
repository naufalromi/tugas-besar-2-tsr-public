package catan.controller;

import catan.api.Player;
import catan.model.asset.Building;
import catan.model.asset.Laboratorium;
import catan.model.graph.Board;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.state.GameStateImpl;
import catan.model.value.TerrainType;
import catan.engine.GameEngine;
import catan.engine.observer.GameStateObserver;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.util.Duration;

public class BoardController implements GameStateObserver {

    @FXML private ScrollPane boardScrollPane;
    @FXML private Pane gameBoardPane;
    @FXML private Pane animationPane;

    private GameEngine gameEngine;
    private boolean isAnimationStarted = false;
    private final double HEX_SIZE = 70.0;
    private final Set<Node> visibleNodes = new java.util.HashSet<>();
    private final Set<Edge> visibleEdges = new java.util.HashSet<>();

    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    public void renderBoard(Board board) {

        if (!isAnimationStarted) {
            startBackgroundAnimations();
            isAnimationStarted = true;
        }

        gameBoardPane.getChildren().clear();
        visibleNodes.clear();
        visibleEdges.clear();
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

        for (Tile tile : tiles) {
            if (tile.getType() != TerrainType.LAUT) {
                visibleNodes.addAll(tile.getCornerNodes());
                visibleEdges.addAll(tile.getBorderEdges());
            }
        }

        drawEdges(board.getEdges(), nodePositions);
        drawNodes(board.getNodes(), nodePositions);
    }

    @Override
    public void onGameStateChanged(GameStateImpl gameState) {
        if (gameState != null) {
            renderBoard(gameState.getBoard());
        }
    }

    private void renderTile(Tile tileData, int tileId, double offsetX, double offsetY) {
        StackPane hexUI = createTileUI(tileData);
        hexUI.setOnMouseClicked(event -> {
            if (gameEngine != null) gameEngine.handleTileClicked(tileId);
        });
        double x = getTileX(tileData, offsetX);
        double y = getTileY(tileData, offsetY);
        hexUI.setLayoutX(x);
        hexUI.setLayoutY(y);
        gameBoardPane.getChildren().add(hexUI);
    }

    private StackPane createTileUI(Tile tileData) {
        StackPane tileContainer = new StackPane();
        tileContainer.setPrefSize((Math.sqrt(3) * HEX_SIZE) - 2, (2 * HEX_SIZE) - 2);

        if (tileData.getType() != TerrainType.LAUT) {
            tileContainer.getStyleClass().add("hex-tile");
            tileContainer.getStyleClass().add(getTerrainCSSClass(tileData.getType()));

            Label terrainLabel = new Label(tileData.getType().name());
            terrainLabel.getStyleClass().add("terrain-label");
            tileContainer.getChildren().add(terrainLabel);
            StackPane.setAlignment(terrainLabel, Pos.TOP_CENTER);
            terrainLabel.setTranslateY(12);
        } else {
            tileContainer.getStyleClass().add("invisible-sea-tile");
        }

        if (tileData.getHasNimon()) {
            Label nimonLabel = new Label("NIMON");
            nimonLabel.getStyleClass().add("nimon-label");

            tileContainer.getChildren().add(nimonLabel);
            StackPane.setAlignment(nimonLabel, Pos.CENTER);
        } else if (tileData.isHarbor()) {
            String resourceName = (tileData.getHarborResource() == null) ? "ANY" : tileData.getHarborResource().name();
            String harborText = tileData.getHarborRatio() + ":1 " + resourceName;

            Label harborLabel = new Label(harborText);
            harborLabel.getStyleClass().add("harbor-label");

            tileContainer.getChildren().add(harborLabel);
            StackPane.setAlignment(harborLabel, Pos.CENTER);
        } else if (tileData.getType() != TerrainType.GURUN && tileData.getType() != TerrainType.LAUT) {
            StackPane token = new StackPane();
            token.getStyleClass().add("circle-token");

            Label numberLabel = new Label(String.valueOf(tileData.getNumber()));
            if (tileData.getNumber() == 6 || tileData.getNumber() == 8) {
                numberLabel.getStyleClass().add("red-token");
            } else {
                numberLabel.getStyleClass().add("number-label");
            }
            token.getChildren().add(numberLabel);

            tileContainer.getChildren().add(token);
            StackPane.setAlignment(token, Pos.CENTER);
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
            Node nodeData = nodes.get(i);

            if (!visibleNodes.contains(nodeData)) {
                continue;
            }

            Point2D point = nodePositions.get(nodeData);
            if (point == null) {
                continue;
            }

            javafx.scene.shape.Shape nodeShape;

            if (nodeData.hasBuilding() && nodeData.getBuilding() != null) {
                Building building = nodeData.getBuilding();
                String ownerColor = building.getOwner().getColor();
                boolean isLaboratorium = building instanceof Laboratorium;

                if (isLaboratorium) {
                    double r = 12.0;
                    double h = Math.sqrt(3) * r / 2;

                    nodeShape = new javafx.scene.shape.Polygon(
                            point.getX(), point.getY() - r,
                            point.getX() + h, point.getY() - r / 2,
                            point.getX() + h, point.getY() + r / 2,
                            point.getX(), point.getY() + r,
                            point.getX() - h, point.getY() + r / 2,
                            point.getX() - h, point.getY() - r / 2
                    );
                } else {
                    nodeShape = new javafx.scene.shape.Rectangle(point.getX() - 8, point.getY() - 8, 16, 16);
                }

                nodeShape.getStyleClass().add("built-node");
                nodeShape.setStyle("-fx-fill: " + ownerColor + ";");

            } else {
                nodeShape = new Circle(point.getX(), point.getY(), 5);
                nodeShape.getStyleClass().add("node-point");
            }

            final int id = i;
            nodeShape.setOnMouseClicked(event -> {
                if (gameEngine != null) gameEngine.handleNodeClicked(id);
            });

            gameBoardPane.getChildren().add(nodeShape);
        }
    }

    private void drawEdges(List<Edge> edges, Map<Node, Point2D> nodePositions) {
        for (int i = 0; i < edges.size(); i++) {
            Edge edgeData = edges.get(i);

            if (!visibleEdges.contains(edgeData)) {
                continue;
            }

            Point2D start = nodePositions.get(edgeData.getStartNode());
            Point2D end = nodePositions.get(edgeData.getEndNode());
            if (start == null || end == null) {
                continue;
            }

            Line edge = new Line(start.getX(), start.getY(), end.getX(), end.getY());
            edge.setPickOnBounds(true);

            if (edgeData.getPipe() != null) {
                Player owner = edgeData.getPipe().getOwner();
                String ownerColor = owner.getColor();

                edge.getStyleClass().add("built-edge");
                edge.setStyle("-fx-stroke: " + ownerColor + ";");
            } else {
                edge.getStyleClass().add("edge-line");
            }

            final int id = i;
            edge.setOnMouseClicked(event -> {
                if (gameEngine != null) gameEngine.handleEdgeClicked(id);
            });

            gameBoardPane.getChildren().add(edge);
        }
    }

    private Group createMiniShip() {
        Polygon hull = new Polygon(
                -10.0, 0.0,
                20.0, 0.0,
                15.0, 10.0,
                -5.0, 10.0
        );
        hull.setFill(Color.web("#5d5440"));

        Polygon sail = new Polygon(
                5.0, 0.0,
                5.0, -20.0,
                18.0, -5.0
        );
        sail.setFill(Color.web("rgba(255, 255, 255, 0.9)"));

        Group ship = new Group(hull, sail);
        ship.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 4, 0, 0, 2);");
        ship.setCache(true);
        ship.setCacheHint(javafx.scene.CacheHint.SPEED);

        return ship;
    }

    private void startBackgroundAnimations() {
        spawnShip(0.0, true, 400.0, 320.0);
        spawnShip(0.5, false, 440.0, 350.0);
    }

    private void spawnShip(double startProgressOffset, boolean isClockwise, double radiusX, double radiusY) {
        Group ship = createMiniShip();
        TranslateTransition bobbing = new TranslateTransition(Duration.seconds(1.5), ship);
        bobbing.setByY(8);
        bobbing.setAutoReverse(true);
        bobbing.setCycleCount(TranslateTransition.INDEFINITE);
        bobbing.setInterpolator(Interpolator.EASE_BOTH);
        bobbing.play();

        Group shipWrapper = new Group(ship);
        animationPane.getChildren().add(shipWrapper);

        final double centerX = 300.0;
        final double centerY = 320.0;
        final double durationSecs = 40.0;

        AnimationTimer orbitTimer = new AnimationTimer() {
            private long startTime = -1;

            @Override
            public void handle(long now) {
                if (startTime < 0) {
                    startTime = now;
                }

                double elapsedSecs = (now - startTime) / 1_000_000_000.0;
                double baseProgress = (elapsedSecs % durationSecs) / durationSecs;
                double progress = (baseProgress + startProgressOffset) % 1.0;

                if (!isClockwise) {
                    progress = 1.0 - progress;
                }

                double angle = progress * 2 * Math.PI;
                double x = centerX + radiusX * Math.cos(angle);
                double y = centerY + radiusY * Math.sin(angle);

                shipWrapper.setLayoutX(x);
                shipWrapper.setLayoutY(y);

                boolean movingLeft = isClockwise ? Math.sin(angle) > 0 : Math.sin(angle) < 0;

                if (movingLeft) {
                    shipWrapper.setScaleX(-1);
                } else {
                    shipWrapper.setScaleX(1);
                }
            }
        };
        orbitTimer.start();
    }
}
