package catan.model.asset;

import catan.api.Player;

public abstract class GameAsset {
    private final String id;
    private final Player owner;

    protected GameAsset(String id, Player owner) {
        this.id = id;
        this.owner = owner;
    }

    public String getId() {
        return id;
    }

    public Player getOwner() {
        return owner;
    }
}
