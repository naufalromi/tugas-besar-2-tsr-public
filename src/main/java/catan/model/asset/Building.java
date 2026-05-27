package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

public abstract class Building extends GameAsset {
    private final Node location;

    protected Building(String id, Player owner, Node location) {
        super(id, owner);
        this.location = location;
    }

    public Node getLocation() {
        return location;
    }

    public abstract int getVictoryPointValue();

    public abstract int getProductionMultiplier();
}
