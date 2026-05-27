package catan.graph;

import catan.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

public class Board {
    private List<Tile> tiles = new ArrayList<>();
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

            tiles.add(new Tile(col, row, type, number, nimonDisini));
        }
    }

    public List<Tile> getTiles() {
        return tiles;
    }
}