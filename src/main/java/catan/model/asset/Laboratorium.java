package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

public class Laboratorium extends Building {
    public Laboratorium(Player owner, Node location) {
        super(owner, location);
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
