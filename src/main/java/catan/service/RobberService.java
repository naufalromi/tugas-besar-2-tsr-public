package catan.service;

import catan.api.GameState;
import catan.api.Player;
import catan.model.graph.Tile;

import java.util.List;

public interface RobberService {
    List<Player> getPlayersRequiredToDiscard(GameState state);
    void discardForSeven(GameState state, Player player);
    void moveRobber(GameState state, Tile destination);
    void stealResource(GameState state, Player source, Player target);
}
