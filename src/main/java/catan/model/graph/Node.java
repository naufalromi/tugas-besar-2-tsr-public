package catan.model.graph;

import catan.model.asset.Building;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Node {//ini tuh yang tempat bangun rumah
    private final List<Tile> adjacentTiles = new ArrayList<>();
    private final List<Edge> adjacentEdges = new ArrayList<>();
    private Building building;

    public List<Tile> getAdjacentTiles() {
        return Collections.unmodifiableList(adjacentTiles);
    }

    public List<Edge> getAdjacentEdges() {
        return Collections.unmodifiableList(adjacentEdges);
    }

    public Building getBuilding() {
        return building;
    }

    public boolean hasBuilding() {
        // Belum diimplementasikan.
        return false;
    }

    public boolean isAdjacentTo(Node other) {
        // Belum diimplementasikan.
        return false;
    }

    public void attachTile(Tile tile) {
        // Belum diimplementasikan.
    }

    public void attachEdge(Edge edge) {
        // Belum diimplementasikan.
    }

    public void placeBuilding(Building building) {
        // Belum diimplementasikan.
    }
}
