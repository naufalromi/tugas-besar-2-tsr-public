package catan.model.value;

import catan.model.graph.Tile;

public class Harbor {
    private final ResourceType type;
    private final int tradeRatio;
    private final Tile SeaTile;

        
    public Harbor(ResourceType type, Tile tile) {
        this.type = type;
        this.tradeRatio = (type == null) ? 3 : 2; // 3:1 untuk generic, 2:1 untuk spesifik
        this.SeaTile = tile;
    }

    public ResourceType getResourceType(){
        return type;
    }

    public int getRatio(){
        return tradeRatio;
    }

    public Tile getTile(){
        return SeaTile;
    }


}
