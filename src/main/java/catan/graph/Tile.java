package catan.graph;

import catan.value.TerrainType;

public class Tile {
    private int col, row;
    private TerrainType type;
    private int number;
    private boolean hasNimon;

    Tile(int col, int row, TerrainType type, int number, boolean hasNimon) {
        this.col = col;
        this.row = row;
        this.type = type;
        this.number = number;
        this.hasNimon = hasNimon;
    }

    // Getter
    public int getCol() { return col; }
    public int getRow() { return row; }
    public TerrainType getType() { return type; }
    public int getNumber() { return number; }
    public boolean getHasNimon() { return hasNimon; }

    // Setter
    public void setHasNimon(boolean status) {
        this.hasNimon = status;
    }
}
