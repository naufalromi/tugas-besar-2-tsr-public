package catan.model.graph;

import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BoardBuilder {
    private final List<TileComponent> tiles = new ArrayList<>();
    private final Set<Position> usedPositions = new HashSet<>();
    private boolean built = false;

    public BoardBuilder addTile(int col, int row, TerrainType type, int number) {
        return addTile(col, row, type, number, false);
    }

    public BoardBuilder addNimonTile(int col, int row, TerrainType type) {
        return addTile(col, row, type, 0, true);
    }

    public BoardBuilder addTile(int col, int row, TerrainType type, int number, boolean hasNimon) {
        if (built) {
            throw new IllegalStateException("Cannot add tile after board has been built");
        }
        if (type == null) {
            throw new IllegalArgumentException("Terrain type cannot be null!");
        }
        if (number < 0) {
            throw new IllegalArgumentException("Tile number cannot be negative");
        }

        Position position = new Position(col, row);
        if (!usedPositions.add(position)) {
            throw new IllegalArgumentException("Tile position already exists: (" + col + ", " + row + ")");
        }

        tiles.add(new Tile(col, row, type, number, hasNimon));
        return this;
    }

    public Board build() {
        if (built) {
            throw new IllegalStateException("BoardBuilder can only build once");
        }
        built = true;
        return new Board(tiles);
    }

    private record Position(int col, int row) {
    }
}
