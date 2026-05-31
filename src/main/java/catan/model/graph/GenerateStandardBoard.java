package catan.model.graph;

import catan.api.MapGeneratorPlugin;
import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GenerateStandardBoard implements MapGeneratorPlugin {
    private static final int[][] STANDARD_COORDINATES = {
                    {0, 1}, {0, 2}, {0, 3},
                {1, 0}, {1, 1}, {1, 2}, {1, 3},
            {2, 0}, {2, 1}, {2, 2}, {2, 3}, {2, 4},
                {3, 0}, {3, 1}, {3, 2}, {3, 3},
                    {4, 1}, {4, 2}, {4, 3}
    };

    // Explicit coordinates for the sea ring surrounding the standard board
    private static final int[][] SEA_COORDINATES = {
            {5, 0}, {5, 1}, {5, 2},
            {4, 3}, {3, 3}, {2, 4},
            {1, 3}, {0, 3}, {-1, 2},
            {-1, 1}, {-1, 0}, {-1, -1},
            {0, -1}, {1, -2}, {2, -2},
            {3, -2}, {4, -1}, {5, -1}
    };

    @Override
    public Board generateBoard() {
        List<TerrainType> terrainPool = createStandardTerrainPool();
        List<Integer> numberPool = createStandardNumberPool();
        BoardBuilder builder = new BoardBuilder();
        int numberIdx = 0;

        Collections.shuffle(terrainPool);
        Collections.shuffle(numberPool);

        for (int i = 0; i < STANDARD_COORDINATES.length; i++) {
            int row = STANDARD_COORDINATES[i][0];
            int col = STANDARD_COORDINATES[i][1];
            TerrainType type = terrainPool.get(i);

            if (type == TerrainType.GURUN) {
                builder.addNimonTile(col, row, type);
            } else {
                builder.addTile(col, row, type, numberPool.get(numberIdx++));
            }
        }

        // Add explicit sea tiles so the board is surrounded by LAUT terrain
        for (int i = 0; i < SEA_COORDINATES.length; i++) {
            int row = SEA_COORDINATES[i][0];
            int col = SEA_COORDINATES[i][1];
            builder.addTile(col, row, TerrainType.LAUT, 0);
        }

        return builder.build();
    }

    private List<TerrainType> createStandardTerrainPool() {
        return new ArrayList<>(Arrays.asList(
                TerrainType.GURUN,
                TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN,
                TerrainType.LADANG, TerrainType.LADANG, TerrainType.LADANG, TerrainType.LADANG,
                TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG,
                TerrainType.BUKIT, TerrainType.BUKIT, TerrainType.BUKIT,
                TerrainType.GUNUNG, TerrainType.GUNUNG, TerrainType.GUNUNG
        ));
    }

    private List<Integer> createStandardNumberPool() {
        return new ArrayList<>(Arrays.asList(
                2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12
        ));
    }
}
