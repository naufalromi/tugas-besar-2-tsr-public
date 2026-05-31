package catan.model.value;

import catan.model.graph.TileComponent;

public class Harbor {
    private final ResourceType type;
    private final int tradeRatio;
    private final TileComponent seaTile;

    public Harbor(ResourceType type, TileComponent tile) {
        this.type = type;
        this.tradeRatio = (type == null) ? 3 : 2; // 3:1 generic, 2:1 specific
        this.seaTile = tile;
    }

    public ResourceType getResourceType(){
        return type;
    }

    public int getRatio(){
        return tradeRatio;
    }

    public TileComponent getTile(){
        return seaTile;
    }

}
