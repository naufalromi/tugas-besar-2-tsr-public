package catan.model.graph;

import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

public class Board {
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
            throw new IllegalArgumentException("Nimons sudah berada di posisi tersebut!");
        }
        if (destination.getType() == TerrainType.LAUT) {
            throw new IllegalArgumentException("Nimons tidak bisa dipindahkan ke Laut!");
        }
        if (robberTile != null) {
            robberTile.setHasNimon(false);
        }
        destination.setHasNimon(true);
        robberTile = destination;
    }
}
