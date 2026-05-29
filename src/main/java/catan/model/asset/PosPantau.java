package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

public class PosPantau extends Building {
    public PosPantau(Player owner, Node location) {
        super(owner, location);
    }

    @Override
    public int getVictoryPointValue() {
        return 1;
    }

    @Override
    public int getProductionMultiplier() {
        return 1;
    }
}