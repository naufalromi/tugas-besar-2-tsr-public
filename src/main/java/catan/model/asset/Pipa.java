package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Edge;

import java.util.Objects;

public class Pipa extends GameAsset {
    private final Edge location;

    public Pipa(String id, Player owner, Edge location) {
        super(id, owner);
        this.location = Objects.requireNonNull(location,
                "Pipe location (Edge) cannot be null.");
    }

    public Edge getLocation() {
        return location;
    }
}