package catan.model.state;

import catan.api.Bank;
import catan.api.GameState;
import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.model.card.Deck;
import catan.model.card.DeckFactory;
import catan.model.graph.Board;
import catan.model.graph.GenerateStandardBoard;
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
    private int initialSetupTurnsCompleted;
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;

    public GameStateImpl() {
        this(new GenerateStandardBoard(), DeckFactory.createDefaultDeck());
    }

    public GameStateImpl(MapGeneratorPlugin mapGenerator) {
        this(mapGenerator, DeckFactory.createDefaultDeck());
    }

    public GameStateImpl(MapGeneratorPlugin mapGenerator, Deck deck) {
        if (mapGenerator == null || deck == null) {
            throw new IllegalArgumentException("Map generator and deck can't be null");
        }

        Board generatedBoard = mapGenerator.generateBoard();
        if (generatedBoard == null) {
            throw new IllegalArgumentException("Generated board can't be null");
        }

        this.board = generatedBoard;
        this.bank = new BankImpl();
        this.deck = deck;
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.turnPhase = TurnPhase.INITIAL_SETUP;
        this.initialSetupTurnsCompleted = 0;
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
        this.initialSetupTurnsCompleted = turnPhase == TurnPhase.INITIAL_SETUP
                ? countPlacedPipes()
                : players.size() * 2;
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

    public int getInitialSetupTurnsCompleted() {
        return initialSetupTurnsCompleted;
    }

    public void setLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    public void setLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    public void advanceToNextPlayer() {
        if (players.isEmpty()) return;

        if (turnPhase == TurnPhase.INITIAL_SETUP) {
            advanceInitialSetupTurn();
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        this.turnPhase = TurnPhase.WAITING_FOR_DICE;

        assert currentPlayerIndex >= 0 && currentPlayerIndex < players.size()
                : "Internal Error: Player list out of bound";
    }

    private void advanceInitialSetupTurn() {
        initialSetupTurnsCompleted++;
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();

        if (initialSetupTurnsCompleted >= players.size() * 2) {
            this.turnPhase = TurnPhase.WAITING_FOR_DICE;
        } else {
            this.turnPhase = TurnPhase.INITIAL_SETUP;
        }

        assert currentPlayerIndex >= 0 && currentPlayerIndex < players.size()
                : "Internal Error: Player list out of bound";
    }

    private int countPlacedPipes() {
        return (int) board.getEdges().stream()
                .filter(edge -> edge.hasPipe())
                .count();
    }
}
