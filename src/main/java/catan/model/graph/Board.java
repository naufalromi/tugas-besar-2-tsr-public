package catan.model.graph;

import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class Board {
    private static final int[] CORNER_X_OFFSETS = {2, 2, 1, 0, 0, 1};
    private static final int[] CORNER_Y_OFFSETS = {1, 3, 4, 3, 1, 0};

    private List<Tile> tiles = new ArrayList<>();
    private List<Node> nodes = new ArrayList<>();
    private List<Edge> edges = new ArrayList<>();
    private Tile robberTile;

    public Board() {
        generateStandardBoard();
    }

    private void generateStandardBoard() {
        List<TerrainType> terrainPool = new ArrayList<>(Arrays.asList(
                TerrainType.GURUN,
                TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN,
                TerrainType.LADANG, TerrainType.LADANG, TerrainType.LADANG, TerrainType.LADANG,
                TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG,
                TerrainType.BUKIT, TerrainType.BUKIT, TerrainType.BUKIT,
                TerrainType.GUNUNG, TerrainType.GUNUNG, TerrainType.GUNUNG
        ));

        List<Integer> numberPool = new ArrayList<>(Arrays.asList(
                2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12
        ));

        Collections.shuffle(terrainPool);
        Collections.shuffle(numberPool);

        int[][] coordinates = {
                {0, 1}, {0, 2}, {0, 3},
                {1, 0}, {1, 1}, {1, 2}, {1, 3},
                {2, 0}, {2, 1}, {2, 2}, {2, 3}, {2, 4},
                {3, 0}, {3, 1}, {3, 2}, {3, 3},
                {4, 1}, {4, 2}, {4, 3}
        };

        int numberIdx = 0;
        for (int i = 0; i < coordinates.length; i++) {
            int row = coordinates[i][0];
            int col = coordinates[i][1];
            TerrainType type = terrainPool.get(i);

            int number = 0;
            boolean thereNimon;

            if (type == TerrainType.GURUN) {
                number = 0;
                thereNimon = true;
            } else {
                number = numberPool.get(numberIdx++);
                thereNimon = false;
            }

            Tile tile = new Tile(col, row, type, number, thereNimon);
            tiles.add(tile);
            if (thereNimon) {
                robberTile = tile;
            }
        }

        initializeGraph();
    }

    private void initializeGraph() {
        Map<PointKey, Node> nodeByPosition = new HashMap<>();
        Map<EdgeKey, Edge> edgeByNodes = new HashMap<>();

        for (Tile tile : tiles) {
            Node[] cornerNodes = new Node[6];
            PointKey[] cornerKeys = new PointKey[6];

            for (int corner = 0; corner < 6; corner++) {
                PointKey key = getCornerKey(tile, corner);
                Node node = nodeByPosition.get(key);

                if (node == null) {
                    node = new Node();
                    nodeByPosition.put(key, node);
                    nodes.add(node);
                }

                node.attachTile(tile);
                tile.attachCornerNode(node);
                cornerNodes[corner] = node;
                cornerKeys[corner] = key;
            }

            for (int corner = 0; corner < 6; corner++) {
                int nextCorner = (corner + 1) % 6;
                EdgeKey key = EdgeKey.of(cornerKeys[corner], cornerKeys[nextCorner]);
                Edge edge = edgeByNodes.get(key);

                if (edge == null) {
                    edge = new Edge(cornerNodes[corner], cornerNodes[nextCorner]);
                    edgeByNodes.put(key, edge);
                    edges.add(edge);
                    cornerNodes[corner].attachEdge(edge);
                    cornerNodes[nextCorner].attachEdge(edge);
                }

                tile.attachBorderEdge(edge);
            }
        }
    }

    private PointKey getCornerKey(Tile tile, int corner) {
        int x = (tile.getCol() * 2) + (tile.getRow() % 2) + CORNER_X_OFFSETS[corner];
        int y = (tile.getRow() * 3) + CORNER_Y_OFFSETS[corner];
        return new PointKey(x, y);
    }

    private record PointKey(int x, int y) implements Comparable<PointKey> {
        @Override
        public int compareTo(PointKey other) {
            int xComparison = Integer.compare(x, other.x);
            if (xComparison != 0) {
                return xComparison;
            }
            return Integer.compare(y, other.y);
        }
    }

    private record EdgeKey(PointKey first, PointKey second) {
        static EdgeKey of(PointKey first, PointKey second) {
            if (first.compareTo(second) <= 0) {
                return new EdgeKey(first, second);
            }
            return new EdgeKey(second, first);
        }
    }

    public List<Tile> getTiles() { return Collections.unmodifiableList(tiles); }
    public List<Node> getNodes() { return Collections.unmodifiableList(nodes); }
    public List<Edge> getEdges() { return Collections.unmodifiableList(edges); }
    public Tile getRobberTile() { return robberTile; }

    public Tile getTileAt(int col, int row) {
        return tiles.stream()
                .filter(t -> t.getCol() == col && t.getRow() == row)
                .findFirst()
                .orElse(null);
    }

    public List<Tile> getTilesByDiceNumber(int diceValue) {
        return tiles.stream()
                .filter(t -> t.producesOn(diceValue))
                .collect(Collectors.toList());
    }

    public List<Node> getAdjacentNodes(Node node) {
        return node.getAdjacentEdges().stream()
                .map(edge -> edge.getOppositeNode(node))
                .collect(Collectors.toList());
    }

    public List<Edge> getAdjacentEdges(Node node) {
        return node.getAdjacentEdges();
    }

    public void moveRobber(Tile destination) {
        if (destination.equals(robberTile)) {
            throw new IllegalArgumentException("Nimon is already on this tile!");
        }
        if (destination.getType() == TerrainType.LAUT) {
            throw new IllegalArgumentException("Nimon cannot be moved to the sea tile!");
        }
        if (robberTile != null) {
            robberTile.setHasNimon(false);
        }
        destination.setHasNimon(true);
        robberTile = destination;
    }
}
