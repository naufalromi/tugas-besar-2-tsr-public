package catan.model.graph;

import catan.model.asset.Building;
import catan.model.value.ResourceType;
import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Node {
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
        return building != null;
    }

    public boolean isAdjacentTo(Node other) {
        return adjacentEdges.stream()
                .anyMatch(edge -> edge.touches(other));
    }

    public boolean isCoastal() {
        return adjacentTiles.stream()
                .anyMatch(tile -> tile.getType() == TerrainType.LAUT);
    }

    public void attachTile(Tile tile) {
        if (!adjacentTiles.contains(tile)) {
            adjacentTiles.add(tile);
        }
    }

    public void attachEdge(Edge edge) {
        if (!adjacentEdges.contains(edge)) {
            adjacentEdges.add(edge);
        }
    }

    public void placeBuilding(Building building) {
        if (this.building != null) {
            throw new IllegalStateException("Titik ini sudah ditempati oleh bangunan lain!");
        }
        this.building = building;
    }
    public Boolean isHarbor() {
        for (Tile tile : adjacentTiles) {
           if (tile.isHarbor()) {
                return true;
           }
        }
        return false;
    }
    public int getHarborRatio() {
        for (Tile tile : adjacentTiles) {
           if (tile.isHarbor()) {
                return tile.getHarborRatio();
           }
        }
        return 0;
    }

    public ResourceType getHarborResource() {
        for (Tile tile : adjacentTiles) {
           if (tile.isHarbor()) {
                return tile.getHarborResource();
           }
        }
        return null;
    }



    public void removeBuilding() {
        this.building = null;
    }
}
