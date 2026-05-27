package catan.model.state;

import catan.api.Bank;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.Deck;
import catan.model.graph.Board;
import catan.model.value.TurnPhase;

import java.util.ArrayList;
import java.util.List;

public class GameStateImpl implements GameState {
    private Board board = new Board();
    private Bank bank = new BankImpl();
    private Deck deck = new Deck();
    private final List<Player> players = new ArrayList<>();
    private int currentPlayerIndex;
    private TurnPhase turnPhase = TurnPhase.ROLL_DICE;

    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    @Override
    public Bank getBank() {
        return bank;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    public Deck getDeck() {
        return deck;
    }

    @Override
    public Player getCurrentPlayer() {
        if (players.isEmpty()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    @Override
    public TurnPhase getTurnPhase() {
        return turnPhase;
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public void setTurnPhase(TurnPhase turnPhase) {
        this.turnPhase = turnPhase;
    }

    public void advanceToNextPlayer() {
        if (players.isEmpty()) {
            return;
        }
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        turnPhase = TurnPhase.ROLL_DICE;
    }
}
