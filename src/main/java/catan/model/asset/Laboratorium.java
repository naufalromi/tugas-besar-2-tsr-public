package catan.model.asset;

import catan.api.Player;
import catan.model.graph.Node;

import java.util.Objects;

public class Laboratorium extends Building {
    public Laboratorium(String id, Player owner, Node location) {

        super(id, owner, location);
    }

    @Override
    public int getVictoryPointValue() {
        return 2;
    }

    @Override
    public int getProductionMultiplier() {
        return 2;
    }
}