package catan.model.graph;

import catan.model.value.TerrainType;
import java.util.List;

public interface TileComponent {
    int getCol();
    int getRow();
    TerrainType getType();
    int getNumber();
    boolean getHasNimon();
    List<Node> getCornerNodes();
    List<Edge> getBorderEdges();

    boolean producesOn(int diceValue);
    boolean canProduceResource();

    // used by graph construction
    void attachCornerNode(Node node);
    void attachBorderEdge(Edge edge);
    void setHasNimon(boolean status);
}

