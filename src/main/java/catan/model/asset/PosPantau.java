package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

public class PosPantau extends Building {
    public PosPantau(String id, Player owner, Node location) {
        super(id, owner, location);
    }

    @Override
    public int getVictoryPointValue() {
        // Belum diimplementasikan.
        return 0;
    }

    @Override
    public int getProductionMultiplier() {
        // Belum diimplementasikan.
        return 0;
    }
}
