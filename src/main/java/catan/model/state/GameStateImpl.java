package catan.model.state;

import catan.api.Bank;
import catan.api.GameState;
import catan.api.Player;
import catan.model.card.Deck;
import catan.model.graph.Board;
import catan.model.value.TurnPhase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameStateImpl implements GameState {
    private final Board board = new Board();
    private final Bank bank = new BankImpl();
    private final Deck deck = new Deck();
    private final List<Player> players = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private TurnPhase turnPhase = TurnPhase.INITIAL_SETUP;
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;

    @Override
    public List<Player> getAllPlayers() {
        return Collections.unmodifiableList(players);
    }

    @Override
    public Bank getBank() { return bank; }

    @Override
    public Board getBoard() { return board; }

    public Deck getDeck() { return deck; }

    @Override
    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    @Override
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }

    @Override
    public TurnPhase getTurnPhase() { return turnPhase; }

    @Override
    public Player getLongestRoadHolder() { return longestRoadHolder; }

    @Override
    public Player getLargestArmyHolder() { return largestArmyHolder; }

    public void addPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Pemain tidak boleh null!");
        }
        players.add(player);
    }

    public void setTurnPhase(TurnPhase turnPhase) {
        if (turnPhase == null) {
            throw new IllegalArgumentException("Fase giliran tidak boleh null!");
        }
        this.turnPhase = turnPhase;
    }

    public void setLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    public void setLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    public void advanceToNextPlayer() {
        if (players.isEmpty()) return;

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        this.turnPhase = TurnPhase.WAITING_FOR_DICE;

        assert currentPlayerIndex >= 0 && currentPlayerIndex < players.size()
                : "Internal Error: Perhitungan giliran pemain keluar dari batas list!";
    }
}