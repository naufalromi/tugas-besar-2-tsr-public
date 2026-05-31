package catan.api;

import catan.model.graph.Board;
import catan.model.value.TurnPhase;
import java.util.List;

public interface GameState {
    List<Player> getAllPlayers();
    Player getCurrentPlayer();
    int getCurrentPlayerIndex();
    TurnPhase getTurnPhase();
    Bank getBank();
    Board getBoard();
    Player getLongestRoadHolder();
    Player getLargestArmyHolder();
    void setTurnPhase(TurnPhase turnPhase);
}