package catan.model.asset;

import catan.api.Player;

import java.util.Objects;

public abstract class GameAsset {
    private final String id;
    private final Player owner;

    protected GameAsset(String id, Player owner) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Asset ID cannot be null or blank.");
        }

        this.owner = Objects.requireNonNull(owner,
                "Asset owner cannot be null.");

        this.id = id;
    }

    public String getId() {
        return id;
    }

    public Player getOwner() {
        return owner;
    }
}