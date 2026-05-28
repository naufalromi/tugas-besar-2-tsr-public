package catan.model.graph;

import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tile {
    private int col, row;
    private TerrainType type;
    private int number;
    private boolean hasNimon;
    private final List<Node> cornerNodes = new ArrayList<>();
    private final List<Edge> borderEdges = new ArrayList<>();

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
    public List<Node> getCornerNodes() { return Collections.unmodifiableList(cornerNodes); }
    public List<Edge> getBorderEdges() { return Collections.unmodifiableList(borderEdges); }

    public boolean producesOn(int diceValue) {
        // Belum diimplementasikan.
        return false;
    }

    public boolean canProduceResource() {
        // Belum diimplementasikan.
        return false;
    }

    public void attachCornerNode(Node node) {
        // Belum diimplementasikan.
    }

    public void attachBorderEdge(Edge edge) {
        // Belum diimplementasikan.
    }

    // Setter
    public void setHasNimon(boolean status) {
        this.hasNimon = status;
    }
}
