package catan.model.graph;

import catan.model.value.ResourceType;

public class HarborTileDecorator extends TileDecorator {
    private final ResourceType resourceType; // null means generic 3:1

    public HarborTileDecorator(TileComponent delegate, ResourceType resourceType) {
        super(delegate);
        this.resourceType = resourceType;
    }

    public boolean hasHarbor() { return true; }

    public ResourceType getHarborResourceType() { return resourceType; }

    public int getTradeRatio() { return (resourceType == null) ? 3 : 2; }
}

