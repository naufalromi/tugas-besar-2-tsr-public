package catan.service;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;

public interface CardService {
    ExperimentCard drawCard(GameState state, Player player);
    void playCard(GameState state, Player player, ExperimentCard card);
}
