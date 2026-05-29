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
    private final Board board;
    private final Bank bank;
    private final Deck deck;
    private final List<Player> players;
    private int currentPlayerIndex;
    private TurnPhase turnPhase;
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;

    public GameStateImpl() {
        this.board = new Board();
        this.bank = new BankImpl();
        this.deck = new Deck();
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.turnPhase = TurnPhase.INITIAL_SETUP;
    }

    public GameStateImpl(Board board, Bank bank, Deck deck, List<Player> players, int currentPlayerIndex, TurnPhase turnPhase) {
        if (board == null || bank == null || deck == null || players == null || turnPhase == null) {
            throw new IllegalArgumentException("Game Data can't be null");
        }
        this.board = board;
        this.bank = bank;
        this.deck = deck;
        this.players = players;
        this.currentPlayerIndex = currentPlayerIndex;
        this.turnPhase = turnPhase;
    }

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
            throw new IllegalArgumentException("Player can't be null");
        }
        players.add(player);
    }

    public void setTurnPhase(TurnPhase turnPhase) {
        if (turnPhase == null) {
            throw new IllegalArgumentException("turnPhase can't be null");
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
                : "Internal Error: Player list out of bound";
    }
}