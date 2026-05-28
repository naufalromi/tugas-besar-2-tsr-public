package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

import java.util.Objects;

public abstract class Building extends GameAsset {
    private final Node location;

    protected Building(String id, Player owner, Node location) {
        super(id, owner);
        this.location = Objects.requireNonNull(location,
                "Building location (Node) cannot be null.");
    }

    public Node getLocation() {
        return location;
    }

    // Polymorphism
    public abstract int getVictoryPointValue();

    public abstract int getProductionMultiplier();
}