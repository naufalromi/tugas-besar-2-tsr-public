package catan.plugin_example.Map;

import catan.api.MapGeneratorPlugin;
import catan.model.graph.Board;
import catan.model.graph.BoardBuilder;
import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MaduraJawaMap implements MapGeneratorPlugin {
    private static final int[][] STANDARD_COORDINATES = {
            {-1, 1}, {-1, 2}, {-1, 3},
            {0, 1}, {0, 2}, {0, 3}, {0, 4},
            {1, 1}, {1, 2}, {1, 3}, {1, 4},
            {2, 1}, {2, 2}, {2, 3}, {2, 4},
            {3, 1}, {3, 2}, {3, 3}, {3, 4},
            {4, 1}, {4, 2}, {4, 3}, {4, 4},
            {5, 0}, {5, 1}, {5, 2}, {5, 3}, {5, 4}, {5, 5},
            {6, 1}, {6, 2}, {6, 3}, {6, 4},
            {7, 2}, {7, 3},
            {8, 2}, {8, 3}
    };

    @Override
    public Board generateBoard() {
        List<TerrainType> terrainPool = createStandardTerrainPool();
        List<Integer> numberPool = createStandardNumberPool();
        BoardBuilder builder = new BoardBuilder();
        int numberIdx = 0;

        Collections.shuffle(numberPool);

        for (int i = 0; i < STANDARD_COORDINATES.length; i++) {
            int row = STANDARD_COORDINATES[i][0];
            int col = STANDARD_COORDINATES[i][1];
            TerrainType type = terrainPool.get(i);

            if (type == TerrainType.GURUN) {
                builder.addNimonTile(col, row, type);
            } else if (type == TerrainType.LAUT) {
                builder.addTile(col, row, type, 0);
            } else {
                builder.addTile(col, row, type, numberPool.get(numberIdx++));
            }
        }

        return builder.build();
    }

    private List<TerrainType> createStandardTerrainPool() {
        return new ArrayList<>(Arrays.asList(
                TerrainType.LAUT, TerrainType.LAUT, TerrainType.LAUT,

                TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN,
                TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN, TerrainType.HUTAN,
                TerrainType.HUTAN, TerrainType.GURUN, TerrainType.HUTAN, TerrainType.HUTAN,

                TerrainType.LAUT, TerrainType.LAUT, TerrainType.LAUT, TerrainType.LAUT,

                TerrainType.KEBUN_PISANG, TerrainType.BUKIT, TerrainType.KEBUN_PISANG, TerrainType.LADANG,
                TerrainType.BUKIT, TerrainType.LADANG, TerrainType.LADANG, TerrainType.LADANG, TerrainType.GUNUNG, TerrainType.GUNUNG,
                TerrainType.GUNUNG, TerrainType.GUNUNG, TerrainType.GUNUNG, TerrainType.GUNUNG,
                TerrainType.KEBUN_PISANG, TerrainType.KEBUN_PISANG,

                TerrainType.LAUT, TerrainType.LAUT
        ));
    }

    private List<Integer> createStandardNumberPool() {
        return new ArrayList<>(Arrays.asList(
                2, 3, 3, 3, 4, 4, 4, 5, 5, 5, 6, 6, 6, 8, 8, 8, 9, 9, 9, 10, 10, 10, 11, 11, 11, 12, 12
        ));
    }
}