package catan.model.state;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import catan.api.Bank;
import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.model.asset.Building;
import catan.model.asset.Laboratorium;
import catan.model.asset.Pipa;
import catan.model.asset.PosPantau;
import catan.model.card.Deck;
import catan.model.card.DeckFactory;
import catan.model.graph.Board;
import catan.model.graph.Edge;
import catan.model.graph.GenerateStandardBoard;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.ResourceType;
import catan.model.value.TurnPhase;
import catan.util.GameSnap;

public class GameStateImpl implements GameState {
    private static final int SPECIAL_CARD_VICTORY_POINTS = 2;

    private final Board board;
    private final Bank bank;
    private final Deck deck;
    private final List<Player> players;
    private int currentPlayerIndex;
    private TurnPhase turnPhase;
    private int initialSetupTurnsCompleted;
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;
    private boolean experimentCardPlayedThisTurn;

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
        this.experimentCardPlayedThisTurn = false;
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
        this.experimentCardPlayedThisTurn = false;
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

    @Override
    public void setTurnPhase(TurnPhase turnPhase) {
        if (turnPhase == null) {
            throw new IllegalArgumentException("turnPhase can't be null");
        }
        this.turnPhase = turnPhase;
    }

    public int getInitialSetupTurnsCompleted() {
        return initialSetupTurnsCompleted;
    }

    public boolean hasPlayedExperimentCardThisTurn() {
        return experimentCardPlayedThisTurn;
    }

    public void setExperimentCardPlayedThisTurn(boolean played) {
        this.experimentCardPlayedThisTurn = played;
    }

    @Override
    public void setLongestRoadHolder(Player player) {
        if (this.longestRoadHolder == player) {
            return;
        }
        removeSpecialCardVictoryPoints(this.longestRoadHolder);
        this.longestRoadHolder = player;
        addSpecialCardVictoryPoints(this.longestRoadHolder);
    }

    @Override
    public void setLargestArmyHolder(Player player) {
        if (this.largestArmyHolder == player) {
            return;
        }
        removeSpecialCardVictoryPoints(this.largestArmyHolder);
        this.largestArmyHolder = player;
        addSpecialCardVictoryPoints(this.largestArmyHolder);
    }

    private void addSpecialCardVictoryPoints(Player player) {
        if (player == null) {
            return;
        }
        for (int i = 0; i < SPECIAL_CARD_VICTORY_POINTS; i++) {
            player.addVictoryPoint();
        }
    }

    private void removeSpecialCardVictoryPoints(Player player) {
        if (player == null) {
            return;
        }
        for (int i = 0; i < SPECIAL_CARD_VICTORY_POINTS; i++) {
            player.removeVictoryPoint();
        }
    }

    public void advanceToNextPlayer() {
        if (players.isEmpty()) return;

        if (turnPhase == TurnPhase.INITIAL_SETUP) {
            advanceInitialSetupTurn();
            experimentCardPlayedThisTurn = false;
            return;
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        this.turnPhase = TurnPhase.WAITING_FOR_DICE;
        experimentCardPlayedThisTurn = false;

        assert currentPlayerIndex >= 0 && currentPlayerIndex < players.size()
                : "Internal Error: Player list out of bound";
    }

    private void advanceInitialSetupTurn() {
        initialSetupTurnsCompleted++;
        int totalPlayers = players.size();

        if (initialSetupTurnsCompleted < totalPlayers) {
            currentPlayerIndex++;
        } else if (initialSetupTurnsCompleted == totalPlayers) {
            // Titik Balik, pemain terakhir mendapat giliran 2x berturut-turut.
        } else if (initialSetupTurnsCompleted < totalPlayers * 2) {
            currentPlayerIndex--;
        }

        if (initialSetupTurnsCompleted >= totalPlayers * 2) {
            this.turnPhase = TurnPhase.WAITING_FOR_DICE;
            this.currentPlayerIndex = 0;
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

    public GameSnap createSnapshot(){
        return createSnapshot(0L);
    }

    public GameSnap createSnapshot(long remainingTurnTimeMs){
        GameSnap res = new GameSnap();
        res.version = "1.0";
        res.timestamp = LocalDateTime.now();
        
        // tiles
        List<Tile> tiles = board.getTiles();
        List<GameSnap.TileSnap> tiledata = tiles.stream().map(tile -> {
            GameSnap.TileSnap snap = new GameSnap.TileSnap();
            snap.row = tile.getRow();
            snap.col = tile.getCol();
            snap.terrainType = tile.getType().toString();
            snap.tokenValue = tile.getNumber();
            return snap;
        }).collect(Collectors.toList());
        res.mapConfig = tiledata;

        // harbors
        List<GameSnap.HarborSnap> harbordata = board.getHarbors().stream().map(harbor -> {
            GameSnap.HarborSnap snap = new GameSnap.HarborSnap();
            snap.resourceType = harbor.getResourceType() != null ? harbor.getResourceType().toString() : null;
            snap.ratio = harbor.getRatio();
            snap.tileCol = harbor.getTile().getCol();
            snap.tileRow = harbor.getTile().getRow();
            return snap;
        }).collect(Collectors.toList());
        res.harbors = harbordata;

        // rob
        GameSnap.TileCoordinateSnap robber = new GameSnap.TileCoordinateSnap();
        robber.row = board.getRobberTile().getRow();
        robber.col = board.getRobberTile().getCol();
        res.robberPosition = robber;

        // players
        List<GameSnap.PlayerSnap> playerdata = players.stream().map(player -> {
            GameSnap.PlayerSnap snap = new GameSnap.PlayerSnap();
            snap.name = player.getName();
            snap.color = player.getColor();
            snap.victoryPoints = player.getVictoryPoint();
            snap.playedKnightCount = player.getPlayedKnightCount();
            Map<String, Integer> resourcemap = new HashMap<>();
            for (ResourceType type : ResourceType.values()) {
                resourcemap.put(type.toString(), player.getResourceCount(type));
            }
            snap.resources = resourcemap;
            snap.developmentCardsCount = player.getCards().size();
            snap.specialCards = player.getCards().stream()
                    .map(card -> card.getClass().getName())
                    .collect(Collectors.toList());
            snap.playedCardClassNames = player.getPlayedCards().stream()
                    .map(card -> card.getClass().getName())
                    .collect(Collectors.toList());
            snap.settlementNodeIds = player.getBuildings().stream().filter(build ->
                build.getVictoryPointValue()==1).map(build ->
                board.getNodes().indexOf(build.getLocation())).collect(Collectors.toList());
            snap.cityNodeIds = player.getBuildings().stream().filter(build ->
                build.getVictoryPointValue()==2).map(build ->
                board.getNodes().indexOf(build.getLocation())).collect(Collectors.toList());
            snap.roadEdgeIds = board.getEdges().stream().filter(edge ->
                edge.hasPipe() && edge.getPipe().getOwner() == player).map(edge ->{
                    int index1 = board.getNodes().indexOf(edge.getStartNode());
                    int index2 = board.getNodes().indexOf(edge.getEndNode());
                    return  Math.min(index1, index2)+ "-" +Math.max(index1, index2);
                }).collect(Collectors.toList());
            return snap;
        }).collect(Collectors.toList());
        res.players = playerdata;
        
        // misc
        res.currentPlayerIndex = currentPlayerIndex;
        res.turnPhase = turnPhase.toString();
        res.remainingDeckCards = deck.remainingCards();
        res.remainingDeckCardClassNames = deck.getCards().stream()
            .map(card -> card.getClass().getName())
            .collect(Collectors.toList());
        res.initialSetupTurnsCompleted = initialSetupTurnsCompleted;
        res.longestRoadHolderName = longestRoadHolder != null ? longestRoadHolder.getName() : null;
        res.largestArmyHolderName = largestArmyHolder != null ? largestArmyHolder.getName() : null;
        res.experimentCardPlayedThisTurn = experimentCardPlayedThisTurn;
        
        // bank
        Map<String, Integer> bankResources = new HashMap<>();
        for (Map.Entry<ResourceType, Integer> entry : bank.getInventory().entrySet()) {
            bankResources.put(entry.getKey().toString(), entry.getValue());
        }
        res.bankResources = bankResources;

        res.remainingTurnTimeMs = remainingTurnTimeMs;
        return res;
    }

    public static GameStateImpl restoreFromSnapshot(GameSnap snap) {
        if (snap == null) {
            throw new IllegalArgumentException("Snapshot cannot be null");
        }

        Board board = Board.fromSnapshot(snap);
        
        // Recreate bank and restore resources
        Bank bank = new BankImpl();
        if (snap.bankResources != null) {
            for (Map.Entry<String, Integer> entry : snap.bankResources.entrySet()) {
                ResourceType type = ResourceType.valueOf(entry.getKey());
                int amount = entry.getValue();
                int currentAmount = bank.getInventory().getOrDefault(type, 0);
                int diff = amount - currentAmount;
                if (diff > 0) {
                    bank.depositResource(type, diff);
                } else if (diff < 0) {
                    bank.takeResource(type, -diff);
                }
            }
        }
        
        Deck deck = rebuildDeckFromSnapshot(snap);
        
        // Recreate players
        List<Player> players = new ArrayList<>();
        Map<Player, GameSnap.PlayerSnap> playerSnapMap = new HashMap<>();
        
        for (GameSnap.PlayerSnap psnap : snap.players) {
            Player player = new PlayerImpl(psnap.name, psnap.color);
            players.add(player);
            playerSnapMap.put(player, psnap);
            
            // Restore resources
            if (psnap.resources != null) {
                for (Map.Entry<String, Integer> entry : psnap.resources.entrySet()) {
                    ResourceType type = ResourceType.valueOf(entry.getKey());
                    int count = entry.getValue();
                    player.addResource(type, count);
                }
            }

            if (psnap.specialCards != null) {
                for (String cardIdentifier : psnap.specialCards) {
                    player.addCards(createCardFromSnapshotIdentifier(cardIdentifier));
                }
            }
            if (psnap.playedCardClassNames != null) {
                for (String cardIdentifier : psnap.playedCardClassNames) {
                    player.addPlayedCard(createCardFromSnapshotIdentifier(cardIdentifier));
                }
            }
            if (player instanceof PlayerImpl playerImpl) {
                playerImpl.setPlayedKnightCount(psnap.playedKnightCount);
            }
        }
        
        // Place settlements, cities, and roads
        for (Map.Entry<Player, GameSnap.PlayerSnap> entry : playerSnapMap.entrySet()) {
            Player player = entry.getKey();
            GameSnap.PlayerSnap psnap = entry.getValue();
            
            // Place settlements
            if (psnap.settlementNodeIds != null) {
                for (int nodeIdx : psnap.settlementNodeIds) {
                    Node node = board.getNodes().get(nodeIdx);
                    PosPantau settlement = new PosPantau(player, node);
                    // Place the building on the node so the graph knows it's occupied
                    node.placeBuilding(settlement);
                    player.addAsset(settlement);
                }
            }
            
            // Place cities (handle upgrades over settlements)
            if (psnap.cityNodeIds != null) {
                for (int nodeIdx : psnap.cityNodeIds) {
                    Node node = board.getNodes().get(nodeIdx);
                    // If node already has a settlement owned by the same player, remove it first
                    if (node.hasBuilding()) {
                        Building existing = node.getBuilding();
                        if (existing instanceof PosPantau && existing.getOwner() == player) {
                            // remove existing settlement from player's asset list via reflection
                            try {
                                if (player instanceof PlayerImpl playerImpl) {
                                    java.lang.reflect.Field assetsField = PlayerImpl.class.getDeclaredField("assets");
                                    assetsField.setAccessible(true);
                                    @SuppressWarnings("unchecked")
                                    java.util.List<Object> assetsList = (java.util.List<Object>) assetsField.get(playerImpl);
                                    assetsList.remove(existing);
                                }
                            } catch (ReflectiveOperationException ignored) {
                                // best-effort removal; if it fails, continue and allow replace on node
                            }
                            node.removeBuilding();
                        } else {
                            throw new IllegalStateException("Cannot place city on node already occupied by another building");
                        }
                    }

                    Laboratorium city = new Laboratorium(player, node);
                    // Place city and register to player
                    node.placeBuilding(city);
                    player.addAsset(city);
                }
            }
            
            // Place roads
            if (psnap.roadEdgeIds != null) {
                for (String edgeId : psnap.roadEdgeIds) {
                    String[] parts = edgeId.split("-");
                    int idx1 = Integer.parseInt(parts[0]);
                    int idx2 = Integer.parseInt(parts[1]);
                    
                    Node node1 = board.getNodes().get(idx1);
                    Node node2 = board.getNodes().get(idx2);
                    
                    Edge edge = board.getEdges().stream()
                        .filter(e -> (e.getStartNode() == node1 && e.getEndNode() == node2) ||
                                     (e.getStartNode() == node2 && e.getEndNode() == node1))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Edge not found for nodes " + idx1 + " and " + idx2));
                    
                    Pipa road = new Pipa(player, edge);
                    edge.placePipe(road);
                    player.addAsset(road);
                }
            }

            setVictoryPoints(player, psnap.victoryPoints);
        }
        
        TurnPhase turnPhase = TurnPhase.valueOf(snap.turnPhase);
        GameStateImpl gameState = new GameStateImpl(board, bank, deck, players, snap.currentPlayerIndex, turnPhase);
        gameState.initialSetupTurnsCompleted = snap.initialSetupTurnsCompleted;
        gameState.longestRoadHolder = findPlayerByName(players, snap.longestRoadHolderName);
        gameState.largestArmyHolder = findPlayerByName(players, snap.largestArmyHolderName);
        gameState.experimentCardPlayedThisTurn = snap.experimentCardPlayedThisTurn;
        
        return gameState;
    }

    private static Deck rebuildDeckFromSnapshot(GameSnap snap) {
        if (snap.remainingDeckCardClassNames == null || snap.remainingDeckCardClassNames.isEmpty()) {
            return DeckFactory.createDefaultDeck();
        }

        List<ExperimentCard> cards = new ArrayList<>();
        for (String cardIdentifier : snap.remainingDeckCardClassNames) {
            cards.add(createCardFromSnapshotIdentifier(cardIdentifier));
        }
        return new Deck(cards);
    }

    private static ExperimentCard createCardFromSnapshotIdentifier(String cardIdentifier) {
        if (cardIdentifier == null || cardIdentifier.isBlank()) {
            throw new IllegalArgumentException("Card identifier cannot be null or blank");
        }

        List<String> candidates = new ArrayList<>();
        candidates.add(cardIdentifier);
        if (!cardIdentifier.contains(".")) {
            candidates.add("catan.model.card." + cardIdentifier);
            candidates.add("catan.plugin_example." + cardIdentifier);
        }

        String mappedClassName = mapDisplayNameToCardClass(cardIdentifier);
        if (mappedClassName != null) {
            candidates.add(mappedClassName);
        }

        for (String candidate : candidates) {
            try {
                Class<?> cardClass = Class.forName(candidate);
                Object card = cardClass.getDeclaredConstructor().newInstance();
                if (card instanceof ExperimentCard experimentCard) {
                    return experimentCard;
                }
            } catch (ReflectiveOperationException ignored) {
                // Try next candidate
            }
        }

        throw new IllegalArgumentException("Unable to restore card from identifier: " + cardIdentifier);
    }

    private static String mapDisplayNameToCardClass(String cardIdentifier) {
        return switch (cardIdentifier) {
            case "Kartu Penjaga (Knight)" -> "catan.model.card.KnightCard";
            case "Kartu Poin Kemenangan (VP)" -> "catan.model.card.VictoryPointCard";
            case "Konstruksi Cepat (Road Building)" -> "catan.model.card.RoadBuildingCard";
            case "Monopoli Nimon (Monopoly)" -> "catan.model.card.MonopolyCard";
            default -> null;
        };
    }

    private static void setVictoryPoints(Player player, int victoryPoints) {
        if (player instanceof PlayerImpl playerImpl) {
            try {
                Field victoryPointField = PlayerImpl.class.getDeclaredField("victoryPoint");
                victoryPointField.setAccessible(true);
                victoryPointField.setInt(playerImpl, victoryPoints);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Failed to restore victory points for player " + player.getName(), exception);
            }
        }
    }

    private static Player findPlayerByName(List<Player> players, String name) {
        if (name == null) {
            return null;
        }
        for (Player player : players) {
            if (name.equals(player.getName())) {
                return player;
            }
        }
        return null;
    }
}
