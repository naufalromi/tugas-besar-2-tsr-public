package catan.plugin_example.map;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import catan.api.MapGeneratorPlugin;
import catan.model.graph.Board;
import catan.model.graph.BoardBuilder;
import catan.model.value.TerrainType;

public class MazeMap implements MapGeneratorPlugin {
    private static final int[][] MAZE_COORDINATES = {
            {0, 0}, {0, 1}, {0, 2}, {0, 3}, {0, 4},
                                            {1, 4},
            {2, 4}, {2, 3}, {2, 2}, {2, 1}, {2, 0},
            {3, 0},
            {4, 0}, {4, 1}, {4, 2}, {4, 3}, {4, 4},
            {5, 4}, {6, 4}
    };

    @Override
    public Board generateBoard() {
        List<TerrainType> terrainPool = createStandardTerrainPool();
        List<Integer> numberPool = createStandardNumberPool();
        BoardBuilder builder = new BoardBuilder();
        int numberIdx = 0;

        Collections.shuffle(terrainPool);
        Collections.shuffle(numberPool);

        for (int i = 0; i < MAZE_COORDINATES.length; i++) {
            int row = MAZE_COORDINATES[i][0];
            int col = MAZE_COORDINATES[i][1];
            TerrainType type = terrainPool.get(i);

            if (type == TerrainType.GURUN) {    
                builder.addNimonTile(col, row, type);
            } else {
                builder.addTile(col, row, type, numberPool.get(numberIdx++));
            }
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