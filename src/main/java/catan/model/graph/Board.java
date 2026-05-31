package catan.model.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import catan.model.value.Harbor;
import catan.model.value.ResourceType;
import catan.model.value.TerrainType;
import catan.util.GameSnap;

public class Board {
    private static final int[] CORNER_X_OFFSETS = {2, 2, 1, 0, 0, 1};
    private static final int[] CORNER_Y_OFFSETS = {1, 3, 4, 3, 1, 0};

    private final List<Tile> tiles = new ArrayList<>();
    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final List<Harbor> harbors = new ArrayList<>();
    private Tile robberTile;

    Board(List<Tile> tiles) {
        this(tiles, true);
    }

    private Board(List<Tile> tiles, boolean initializeHarbors) {
        if (tiles == null) {
            throw new IllegalArgumentException("Tiles cannot be null!");
        }
        this.tiles.addAll(tiles);
        initializeRobberTile();
        initializeGraph();
        if (initializeHarbors) {
            initializeHarbors();
        }
    }

    public static Board fromSnapshot(GameSnap snap) {
        if (snap == null || snap.mapConfig == null || snap.robberPosition == null) {
            throw new IllegalArgumentException("Snapshot data cannot be null");
        }

        List<Tile> snapshotTiles = new ArrayList<>();
        for (GameSnap.TileSnap tileSnap : snap.mapConfig) {
            if (tileSnap == null) {
                continue;
            }

            TerrainType terrainType = TerrainType.valueOf(tileSnap.terrainType);
            boolean hasNimon = tileSnap.col == snap.robberPosition.col && tileSnap.row == snap.robberPosition.row;
            snapshotTiles.add(new Tile(tileSnap.col, tileSnap.row, terrainType, tileSnap.tokenValue, hasNimon));
        }

        Board board = new Board(snapshotTiles, false);
        board.restoreHarborsFromSnapshot(snap.harbors);
        return board;
    }

    private void restoreHarborsFromSnapshot(List<GameSnap.HarborSnap> harborSnaps) {
        harbors.clear();
        if (harborSnaps == null) {
            return;
        }

        for (GameSnap.HarborSnap harborSnap : harborSnaps) {
            if (harborSnap == null) {
                continue;
            }

            Tile tile = getTileAt(harborSnap.tileCol, harborSnap.tileRow);
            if (tile == null) {
                throw new IllegalArgumentException(
                        "Harbor tile not found at (" + harborSnap.tileCol + ", " + harborSnap.tileRow + ")"
                );
            }

            ResourceType harborType = harborSnap.resourceType == null
                    ? null
                    : ResourceType.valueOf(harborSnap.resourceType);
            tile.setResourceType(harborType);
            harbors.add(new Harbor(harborType, tile));
        }
    }

    private void initializeRobberTile() {
        for (Tile tile : tiles) {
            if (tile.getHasNimon()) {
                if (robberTile != null) {
                    throw new IllegalArgumentException("Board cannot have more than one Nimon tile!");
                }
                robberTile = tile;
            }
        }

        if (robberTile == null) {
            throw new IllegalArgumentException("Board must have one Nimon tile!");
        }
    }

    private void initializeHarbors() {
        // Collect sea tiles
        List<Tile> seaTiles = tiles.stream()
                .filter(t -> t.getType() == TerrainType.LAUT)
                .collect(Collectors.toList());

        if (seaTiles.size() < 9) {
            throw new IllegalStateException("Not enough sea tiles to place harbors (need 9)");
        }

        // Prepare harbor types: one for each resource (2:1) and four generic (3:1)
        List<ResourceType> harborTypes = new ArrayList<>();
        Collections.addAll(harborTypes, ResourceType.values());
        // add four generic harbors represented by null
        for (int i = 0; i < 4; i++) harborTypes.add(null);

        // Randomize placement
        Collections.shuffle(seaTiles);
        Collections.shuffle(harborTypes);

        // Pick first 9 sea tiles and assign harbor types
        for (int i = 0; i < 9; i++) {
            Tile sea = seaTiles.get(i);
            seaTiles.get(i).setResourceType(harborTypes.get(i)); // Set harbor type on the tile for reference
            ResourceType type = harborTypes.get(i);
            harbors.add(new Harbor(type, sea));
        }
    }

    private void initializeGraph() {
        Map<PointKey, Node> nodeByPosition = new HashMap<>();
        Map<EdgeKey, Edge> edgeByNodes = new HashMap<>();

        for (Tile tile : tiles) {
            if (tile.getType() == TerrainType.LAUT) {
                continue;
            }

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

        for (Tile tile : tiles) {
            if (tile.getType() != TerrainType.LAUT) {
                continue;
            }

            for (int corner = 0; corner < 6; corner++) {
                Node coastalNode = nodeByPosition.get(getCornerKey(tile, corner));
                if (coastalNode != null) {
                    coastalNode.attachTile(tile);
                }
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
    public List<Harbor> getHarbors() { return Collections.unmodifiableList(harbors); }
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
