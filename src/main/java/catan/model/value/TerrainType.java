package catan.model.value;

public enum TerrainType {
    HUTAN, BUKIT, LADANG, GUNUNG, KEBUN_PISANG, GURUN, LAUT;
    public boolean producesResource() {
        return this != GURUN && this != LAUT;
    }
    public ResourceType getResourceType() {
        switch (this) {
            case HUTAN:
                return ResourceType.KAYU;
            case BUKIT:
                return ResourceType.BATUBATA;
            case LADANG:
                return ResourceType.GANDUM;
            case GUNUNG:
                return ResourceType.BIJIH;
            case KEBUN_PISANG:
                return ResourceType.BANANA;
            case GURUN:
            case LAUT:
            default:
                return null;
        }
    }
}