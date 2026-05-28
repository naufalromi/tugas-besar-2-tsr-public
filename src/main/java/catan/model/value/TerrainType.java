package catan.model.value;

public enum TerrainType {
    HUTAN, BUKIT, LADANG, GUNUNG, KEBUN_PISANG, GURUN, LAUT;
    public boolean producesResource() {
        return this != GURUN && this != LAUT;
    }
}