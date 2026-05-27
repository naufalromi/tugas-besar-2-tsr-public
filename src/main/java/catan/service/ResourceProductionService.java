package catan.service;

import catan.api.GameState;
import catan.model.graph.Tile;
import catan.model.value.DiceRoll;

public interface ResourceProductionService {
    void distributeResources(GameState state, DiceRoll roll);
    void distributeFromTile(GameState state, Tile tile);
}
