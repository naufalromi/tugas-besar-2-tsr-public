package catan.model.graph;

import catan.model.value.ResourceType;
import catan.model.value.TerrainType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tile {
    private final int col;
    private final int row;
    private final TerrainType type;
    private final int number;
    private boolean hasNimon;
    private boolean isHarbor;
    private ResourceType harborResource; // null if no harbor
    private int harborRatio; // 0 if no harbor

    private final List<Node> cornerNodes = new ArrayList<>();
    private final List<Edge> borderEdges = new ArrayList<>();

    Tile(int col, int row, TerrainType type, int number, boolean hasNimon) {
        this.col = col;
        this.row = row;
        this.type = type;
        this.number = number;
        this.hasNimon = hasNimon;
    }

    public int getCol() { return col; }
    public int getRow() { return row; }
    public TerrainType getType() { return type; }
    public int getNumber() { return number; }
    public boolean getHasNimon() { return hasNimon; }
    public List<Node> getCornerNodes() { return Collections.unmodifiableList(cornerNodes); }
    public List<Edge> getBorderEdges() { return Collections.unmodifiableList(borderEdges); }

    public boolean producesOn(int diceValue) {
        return canProduceResource() && this.number == diceValue;
    }

    public boolean canProduceResource() {
        return type != TerrainType.GURUN &&
                type != TerrainType.LAUT &&
                !hasNimon;
    }

    public void attachCornerNode(Node node) {
        if (!cornerNodes.contains(node)) cornerNodes.add(node);
    }

    public void attachBorderEdge(Edge edge) {
        if (!borderEdges.contains(edge)) borderEdges.add(edge);
    }

    public void setHasNimon(boolean status) {
        this.hasNimon = status;
    }

    public void setResourceType(ResourceType type){
        this.isHarbor = true;
        this.harborResource = type;
        this.harborRatio = (type == null) ? 3 : 2;
    }

    public boolean isHarbor() {
        return isHarbor;
    }

    public ResourceType getHarborResource(){
        return harborResource;
    }

    public int getHarborRatio(){
        return harborRatio;
    }
}