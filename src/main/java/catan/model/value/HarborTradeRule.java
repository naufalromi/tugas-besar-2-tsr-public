package catan.model.value;


public class HarborTradeRule {
    private final ResourceType resourceType;
    private final int ratio;

    public HarborTradeRule(ResourceType resourceType, int ratio) {
        if (ratio <= 0) {
            throw new IllegalArgumentException("Harbor trade ratio must be positive.");
        }
        this.resourceType = resourceType;
        this.ratio = ratio;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public int getRatio() {
        return ratio;
    }

    public boolean appliableTo(ResourceType offeredResource) {
        return resourceType == null || resourceType == offeredResource;
    }
}
