package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Edge;

public class Pipa extends GameAsset {
    private final Edge location;

    public Pipa(String id, Player owner, Edge location) {
        super(id, owner);
        this.location = location;
    }

    public Edge getLocation() {
        return location;
    }
}
