package catan.model.asset;

import catan.api.Player;

public abstract class GameAsset {
    private final Player owner;

    protected GameAsset(Player owner) {
        this.owner = owner;
    }

    public Player getOwner() {
        return owner;
    }
}
