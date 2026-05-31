package catan.model.graph;

import catan.model.value.ResourceType;
import catan.model.value.TerrainType;
import catan.model.value.Harbor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Board {
    private static final int[] CORNER_X_OFFSETS = {2, 2, 1, 0, 0, 1};
    private static final int[] CORNER_Y_OFFSETS = {1, 3, 4, 3, 1, 0};

    private List<TileComponent> tiles = new ArrayList<>();
    private List<Node> nodes = new ArrayList<>();
    private List<Edge> edges = new ArrayList<>();
    private List<Harbor> harbors = new ArrayList<>();
    private TileComponent robberTile;

    Board(List<TileComponent> tiles) {
        if (tiles == null) {
            throw new IllegalArgumentException("Tiles cannot be null!");
        }
        this.tiles.addAll(tiles);
        // Initialize harbors (may decorate sea tiles) before building graph so nodes reference decorated tiles
        initializeHarbors();
        initializeRobberTile();
        initializeGraph();
    }

    private void initializeRobberTile() {
        for (TileComponent tile : tiles) {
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
        List<TileComponent> seaTiles = tiles.stream()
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

        // Pick first 9 sea tiles, decorate them and assign harbor types
        for (int i = 0; i < 9; i++) {
            TileComponent sea = seaTiles.get(i);
            ResourceType type = harborTypes.get(i);

            // Decorate the sea tile with a HarborTileDecorator and replace in tiles list
            HarborTileDecorator decorated = new HarborTileDecorator(sea, type);
            int idx = tiles.indexOf(sea);
            if (idx >= 0) {
                tiles.set(idx, decorated);
            }

            harbors.add(new Harbor(type, decorated));
        }
    }

    private void initializeGraph() {
        Map<PointKey, Node> nodeByPosition = new HashMap<>();
        Map<EdgeKey, Edge> edgeByNodes = new HashMap<>();

        for (TileComponent tile : tiles) {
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

    private PointKey getCornerKey(TileComponent tile, int corner) {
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

    public List<TileComponent> getTiles() { return Collections.unmodifiableList(tiles); }
    public List<Harbor> getHarbors() { return Collections.unmodifiableList(harbors); }
    public List<Node> getNodes() { return Collections.unmodifiableList(nodes); }
    public List<Edge> getEdges() { return Collections.unmodifiableList(edges); }
    public TileComponent getRobberTile() { return robberTile; }

    public TileComponent getTileAt(int col, int row) {
        return tiles.stream()
                .filter(t -> t.getCol() == col && t.getRow() == row)
                .findFirst()
                .orElse(null);
    }

    public List<TileComponent> getTilesByDiceNumber(int diceValue) {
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

    public void moveRobber(TileComponent destination) {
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
