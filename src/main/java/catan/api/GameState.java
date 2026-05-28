package catan.api;

import catan.model.graph.Board;
import catan.model.value.TurnPhase;

import java.util.List;

public interface GameState {
    Board getBoard();
    List<Player> getAllPlayers();
    Bank getBank();
    Player getCurrentPlayer();
    int getCurrentPlayerIndex();
    TurnPhase getTurnPhase();
}

