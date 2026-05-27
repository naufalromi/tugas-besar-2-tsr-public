package catan.model.graph;

import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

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
            boolean nimonDisini = false;

            if (type == TerrainType.GURUN) {
                number = 0;
                nimonDisini = true;
            } else {
                number = numberPool.get(numberIdx++);
            }

            Tile tile = new Tile(col, row, type, number, nimonDisini);
            tiles.add(tile);
            if (nimonDisini) {
                robberTile = tile;
            }
        }
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public Tile getRobberTile() {
        return robberTile;
    }

    public Tile getTileAt(int col, int row) {
        // Belum diimplementasikan.
        return null;
    }

    public List<Tile> getTilesByDiceNumber(int diceValue) {
        // Belum diimplementasikan.
        return Collections.emptyList();
    }

    public List<Node> getAdjacentNodes(Node node) {
        // Belum diimplementasikan.
        return Collections.emptyList();
    }

    public List<Edge> getAdjacentEdges(Node node) {
        // Belum diimplementasikan.
        return Collections.emptyList();
    }

    public void moveRobber(Tile destination) {
        // Belum diimplementasikan.
    }
}
