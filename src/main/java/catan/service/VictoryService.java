package catan.service;

import catan.api.GameState;
import catan.api.Player;

import java.util.Optional;

public interface VictoryService {
    int calculateVictoryPoints(GameState state, Player player);
    boolean hasWon(GameState state, Player player);
    Optional<Player> findWinner(GameState state);
}
