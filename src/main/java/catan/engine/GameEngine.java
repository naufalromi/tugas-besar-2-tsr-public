package catan.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import catan.api.Action;
import catan.api.Bot;
import catan.api.ExperimentCard;
import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.dialog.BuildConfirmController;
import catan.dialog.DialogController;
import catan.engine.observer.GameStateObserver;
import catan.engine.state.TurnStateContext;
import catan.engine.state.TurnStateFactory;
import catan.exceptions.MoneyNotInsufficient;
import catan.model.action.EndInitialSetupAction;
import catan.model.action.EndTurnAction;
import catan.model.card.DeckFactory;
import catan.model.card.MonopolyCard;
import catan.model.graph.Edge;
import catan.model.graph.GenerateStandardBoard;
import catan.model.graph.Node;
import catan.model.state.GameStateImpl;
import catan.model.state.PlayerImpl;
import catan.model.value.DiceRoll;
import catan.model.value.ResourceType;
import catan.model.value.TradeOffer;
import catan.model.value.TurnPhase;
import catan.service.BuildService;
import catan.service.CardService;
import catan.service.DiceService;
import catan.service.ResourceProductionService;
import catan.service.RobberService;
import catan.service.TradeService;
import catan.service.VictoryService;
import javafx.animation.PauseTransition;
import javafx.scene.control.ChoiceDialog;
import javafx.util.Duration;

public class GameEngine implements TurnStateContext {
    private final GameView view;
    private final DiceService diceService = new DiceService();
    private MapGeneratorPlugin mapGenerator = new GenerateStandardBoard();
    private final RobberService robberService = new RobberService();
    private final TradeService tradeService = new TradeService();
    private final TurnStateFactory turnStateFactory = new TurnStateFactory();
    private final List<GameStateObserver> observers = new ArrayList<>();

    private GameStateImpl gameState;
    private CardService cardService;
    private VictoryService victoryService;
    private BuildService buildService;
    private ResourceProductionService resourceProductionService;
    private int secondsRemaining = 90;
    private Thread timerThread;
    private volatile boolean isTimerRunning = false;
    private boolean initialSetupWatchPostBuilt;
    private long gameStartTime;
    private int freeRoadsBuilt;
    private boolean botTurnRunning;
    private int botActionsThisTurn;

    private static final int MAX_BOT_ACTIONS_PER_TURN = 64;

    public GameEngine(GameView view) {
        this.view = view;
    }

    public void addObserver(GameStateObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void initializeGame(List<Player> players, MapGeneratorPlugin mapGeneratorOverride) {
        List<Player> startingPlayers = players == null || players.isEmpty()
                ? createDefaultPlayers()
                : players;
        mapGenerator = (mapGeneratorOverride != null) ? mapGeneratorOverride : new GenerateStandardBoard();
        secondsRemaining = 90;
        initialSetupWatchPostBuilt = false;
        freeRoadsBuilt = 0;
        botTurnRunning = false;
        botActionsThisTurn = 0;
        gameStartTime = System.currentTimeMillis();
        setupGameState(startingPlayers);
        refreshGameView();
        view.updateTimerLabel(secondsRemaining);
        log("Game dimulai! Giliran " + gameState.getCurrentPlayer().getName());
        setupTimer();
        executeBotTurn();
    }

    public void setGameState(GameStateImpl loadedGameState) {
        if (loadedGameState == null) {
            throw new IllegalArgumentException("Loaded GameState can't be null");
        }
        if (loadedGameState.getAllPlayers().isEmpty()) {
            throw new IllegalArgumentException("Loaded GameState must have at least one player");
        }

        gameState = loadedGameState;
        cardService = new CardService(gameState.getDeck(), gameState);
        buildService = new BuildService(gameState);
        victoryService = new VictoryService(cardService);
        resourceProductionService = new ResourceProductionService(
                gameState.getBoard(),
                gameState.getBank(),
                gameState.getAllPlayers()
        );

        secondsRemaining = 90;
        initialSetupWatchPostBuilt = false;
        freeRoadsBuilt = 0;
        botTurnRunning = false;
        botActionsThisTurn = 0;
        refreshGameView();
        view.updateTimerLabel(secondsRemaining);
        log("Game dimuat! Giliran " + gameState.getCurrentPlayer().getName());
        setupTimer();
        executeBotTurn();
    }

    private void setupGameState(List<Player> players) {
        gameState = new GameStateImpl(mapGenerator, DeckFactory.createDefaultDeck());
        cardService = new CardService(gameState.getDeck(), gameState);
        victoryService = new VictoryService(cardService);
        for (Player player : players) {
            gameState.addPlayer(player);
        }
        buildService = new BuildService(gameState);
        resourceProductionService = new ResourceProductionService(
                gameState.getBoard(),
                gameState.getBank(),
                gameState.getAllPlayers()
        );
    }

    private List<Player> createDefaultPlayers() {
        return List.of(
                new PlayerImpl("Player 1", "#e74c3c"),
                new PlayerImpl("Player 2", "#3498db"),
                new PlayerImpl("Player 3", "#2ecc71")
        );
    }

    private void stopTimer() {
        isTimerRunning = false;
        if (timerThread != null && timerThread.isAlive()) {
            timerThread.interrupt();
        }
    }

    private void setupTimer() {
        stopTimer();
        isTimerRunning = true;

        timerThread = new Thread(() -> {
            while (isTimerRunning) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }

                if (gameState == null) {
                    continue;
                }

                TurnPhase currentPhase = gameState.getTurnPhase();
                if (currentPhase == TurnPhase.INITIAL_SETUP ||
                        currentPhase == TurnPhase.WAITING_FOR_DICE ||
                        currentPhase == TurnPhase.MOVING_ROBBER ||
                        currentPhase == TurnPhase.ROAD_BUILDING ||
                        currentPhase == TurnPhase.GAME_OVER) {
                    continue;
                }
                secondsRemaining--;
                javafx.application.Platform.runLater(() -> {
                    view.updateTimerLabel(secondsRemaining);
                    if (secondsRemaining <= 0) {
                        handleEndTurn();
                    }
                });
            }
        });

        timerThread.setDaemon(true);
        timerThread.start();
    }

    public void refreshGameView() {
        for (GameStateObserver observer : observers) {
            observer.onGameStateChanged(gameState);
        }
        view.setBottomBarVisible(gameState != null
                && !isInitialSetupPhase()
                && gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER
                && !isRoadBuildingPhase());
    }

    /**
     * Set remaining turn time in milliseconds and update the view.
     */
    public void setRemainingTurnTimeMs(long remainingMs) {
        if (remainingMs <= 0) {
            this.secondsRemaining = 90;
        } else {
            this.secondsRemaining = (int) Math.max(1L, (remainingMs + 999L) / 1000L);
        }
        view.updateTimerLabel(this.secondsRemaining);
    }

    public void handleRollDice() {
        turnStateFactory.create(this).handleRollDice();
    }

    public void handleEndTurn() {
        turnStateFactory.create(this).handleEndTurn();
        resetTurnTimer();
        view.updateTimerLabel(secondsRemaining);
    }

    public void handleNodeClicked(int nodeId) {
        List<Node> nodes = gameState.getBoard().getNodes();
        if (nodeId < 0 || nodeId >= nodes.size()) {
            log("Node " + nodeId + " belum terhubung ke model board.");
            return;
        }
        turnStateFactory.create(this).handleNodeClicked(nodes.get(nodeId), nodeId);
    }

    public void handleEdgeClicked(int edgeId) {
        List<Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return;
        }
        turnStateFactory.create(this).handleEdgeClicked(edges.get(edgeId), edgeId);
    }

    public void handleTileClicked(int tileId) {
        List<catan.model.graph.Tile> tiles = gameState.getBoard().getTiles();
        if (tileId < 0 || tileId >= tiles.size()) {
            log("Tile " + tileId + " belum terhubung ke model board.");
            return;
        }
        turnStateFactory.create(this).handleTileClicked(tiles.get(tileId), tileId);
    }

    public boolean buildWatchPost(int nodeId) {
        if (gameState == null) {
            return false;
        }

        List<Node> nodes = gameState.getBoard().getNodes();
        if (nodeId < 0 || nodeId >= nodes.size()) {
            log("Node " + nodeId + " belum terhubung ke model board.");
            return false;
        }

        TurnPhase phase = gameState.getTurnPhase();
        if (phase == TurnPhase.INITIAL_SETUP && initialSetupWatchPostBuilt) {
            log("Initial setup: Pos Pantau sudah dibangun. Sekarang bangun 1 Pipa.");
            return false;
        }
        if (phase != TurnPhase.INITIAL_SETUP && phase != TurnPhase.MAIN_PHASE) {
            log("Bangunan hanya bisa dibuat setelah lempar dadu.");
            return false;
        }

        Node node = nodes.get(nodeId);
        if (node.hasBuilding()) {
            log("Gagal membangun Pos Pantau: Node " + nodeId + " sudah memiliki bangunan.");
            return false;
        }
        if (!buildService.canBuildOnNode(node)) {
            log("Gagal membangun Pos Pantau: lokasi tidak valid.");
            return false;
        }

        try {
            buildService.buildWatchPost(node);
        } catch (MoneyNotInsufficient exception) {
            log("Gagal membangun Pos Pantau: resource tidak cukup.");
            return false;
        } catch (IllegalArgumentException exception) {
            log("Gagal membangun Pos Pantau: " + exception.getMessage());
            return false;
        }

        if (phase == TurnPhase.INITIAL_SETUP) {
            initialSetupWatchPostBuilt = true;
        }
        log(gameState.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + nodeId);
        refreshGameView();
        return true;
    }

    public boolean buildPipe(int edgeId) {
        if (gameState == null) {
            return false;
        }

        List<Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return false;
        }

        TurnPhase phase = gameState.getTurnPhase();
        if (phase == TurnPhase.INITIAL_SETUP && !initialSetupWatchPostBuilt) {
            log("Initial setup: bangun Pos Pantau terlebih dahulu.");
            return false;
        }
        if (phase != TurnPhase.INITIAL_SETUP
                && phase != TurnPhase.MAIN_PHASE
                && phase != TurnPhase.ROAD_BUILDING) {
            log("Pipa hanya bisa dibuat setelah lempar dadu.");
            return false;
        }

        Edge edge = edges.get(edgeId);
        if (!buildService.canBuildOnEdge(edge)) {
            log((phase == TurnPhase.ROAD_BUILDING ? "Mode Road Building: " : "")
                    + "Edge " + edgeId + " sudah memiliki Pipa.");
            return false;
        }

        try {
            buildService.buildPipe(edge);
        } catch (MoneyNotInsufficient exception) {
            log("Gagal membangun Pipa: resource tidak cukup.");
            return false;
        } catch (IllegalArgumentException exception) {
            log("Gagal membangun Pipa: " + exception.getMessage());
            return false;
        }

        if (phase == TurnPhase.ROAD_BUILDING) {
            int built = incrementFreeRoadsBuilt();
            log(gameState.getCurrentPlayer().getName()
                    + " membangun Pipa gratis di Edge " + edgeId + " (" + built + "/2)");
            if (built >= 2) {
                gameState.setTurnPhase(TurnPhase.MAIN_PHASE);
                resetFreeRoadsBuilt();
                log("Road Building selesai. Kembali ke main phase.");
            } else {
                log("Silakan bangun Pipa gratis ke-2.");
            }
        } else {
            log(gameState.getCurrentPlayer().getName() + " membangun Pipa di Edge " + edgeId);
        }

        refreshGameView();
        return true;
    }

    public void handleDeclareWin() {
        if (!victoryService.VPSufficientToWin(getCurrentPlayer())) {
            log("vp anda tidak cukup untuk menang");
            return;
        }
        stopTimer();
        gameState.setTurnPhase(TurnPhase.GAME_OVER);
        refreshGameView();

        Player winner = victoryService.findWinner(gameState);
        if (winner == null || winner.getVictoryPoint() == 0) {
            winner = gameState.getCurrentPlayer();
        }
        view.showResult(gameState, winner, formatPlayTime(System.currentTimeMillis() - gameStartTime));
    }

    private String formatPlayTime(long elapsedMillis) {
        long hours = (elapsedMillis / (1000 * 60 * 60)) % 24;
        long minutes = (elapsedMillis / (1000 * 60)) % 60;
        long seconds = (elapsedMillis / 1000) % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public Player getCurrentPlayer() {
        return gameState.getCurrentPlayer();
    }

    public List<Player> getPlayerTradeTargets(ResourceType requestedResource, int requestedAmount) {
        return tradeService.getPlayerTradeTargets(gameState, requestedResource, requestedAmount);
    }

    public boolean canUsePlayerTrade() {
        return tradeService.canUsePlayerTrade(gameState);
    }

    public List<Integer> getBankTradeRatios(ResourceType offeredResource) {
        return tradeService.getBankTradeRatios(gameState, getCurrentPlayer(), offeredResource);
    }

    public TradeOffer createBankTradeOffer(ResourceType offeredResource, int offeredAmount,
                                           ResourceType requestedResource, int requestedAmount) {
        return tradeService.createBankTradeOffer(
                getCurrentPlayer(),
                offeredResource,
                offeredAmount,
                requestedResource,
                requestedAmount
        );
    }

    public TradeOffer createPlayerTradeOffer(Player source, Player target, ResourceType offeredResource,
                                             int offeredAmount, ResourceType requestedResource, int requestedAmount) {
        return tradeService.createPlayerTradeOffer(
                gameState,
                source,
                target,
                offeredResource,
                offeredAmount,
                requestedResource,
                requestedAmount
        );
    }

    public Map<ResourceType, Integer> getPlayerResourceCounts(Player player) {
        return tradeService.getPlayerResourceCounts(player);
    }

    public DiceRoll rollDice() {
        DiceRoll roll = diceService.roll();
        log("Hasil dadu: " + describeRoll(roll));
        return roll;
    }

    public DiceRoll fixedRoll(int firstDie, int secondDie) {
        if (!canUseTurnActions()) {
            logBlockedTurnAction();
            return null;
        }

        try {
            DiceRoll roll = diceService.fixedRoll(firstDie, secondDie);
            log("Dadu manual: " + describeRoll(roll));
            return roll;
        } catch (IllegalArgumentException exception) {
            log("Dadu manual gagal: " + exception.getMessage());
            return null;
        }
    }

    public void applyDiceRoll(DiceRoll roll) {
        if (roll == null) {
            return;
        }
        if (roll.triggersRobber()) {
            handleSevenRoll();
            return;
        }

        resourceProductionService.distributeResources(roll);
        gameState.setTurnPhase(TurnPhase.MAIN_PHASE);
        refreshGameView();
    }

    public void startTurn() {
        refreshGameView();
        executeBotTurn();
    }

    public void executeBotTurn() {
        if (gameState == null
                || gameState.getTurnPhase() == TurnPhase.GAME_OVER
                || !(gameState.getCurrentPlayer() instanceof Bot)
                || botTurnRunning) {
            return;
        }

        botTurnRunning = true;
        botActionsThisTurn = 0;
        scheduleNextBotAction();
    }

    private void scheduleNextBotAction() {
        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(event -> executeBotAction());
        pause.play();
    }

    private void executeBotAction() {
        if (gameState == null
                || gameState.getTurnPhase() == TurnPhase.GAME_OVER
                || !(gameState.getCurrentPlayer() instanceof Bot bot)) {
            botTurnRunning = false;
            return;
        }

        Player actor = gameState.getCurrentPlayer();
        Action action;
        try {
            action = bot.takeTurn(gameState);
        } catch (RuntimeException exception) {
            log("Bot " + actor.getName() + " gagal memilih aksi: " + exception.getMessage());
            botTurnRunning = false;
            return;
        }

        if (action == null) {
            log("Bot " + actor.getName() + " tidak mengembalikan aksi.");
            botTurnRunning = false;
            return;
        }

        try {
            action.execute(this);
        } catch (RuntimeException exception) {
            log("Bot " + actor.getName() + " gagal menjalankan "
                    + action.getClass().getSimpleName() + ": " + exception.getMessage());
            refreshGameView();
            botTurnRunning = false;
            return;
        }

        botActionsThisTurn++;
        if (isBotTurnFinished(action, actor)) {
            botTurnRunning = false;
            return;
        }

        if (botActionsThisTurn >= MAX_BOT_ACTIONS_PER_TURN) {
            log("Bot " + actor.getName() + " dihentikan karena terlalu banyak aksi dalam satu giliran.");
            botTurnRunning = false;
            return;
        }

        scheduleNextBotAction();
    }

    private boolean isBotTurnFinished(Action action, Player actor) {
        return action instanceof EndTurnAction
                || action instanceof EndInitialSetupAction
                || gameState.getTurnPhase() == TurnPhase.GAME_OVER
                || gameState.getCurrentPlayer() != actor;
    }

    public boolean executeTrade(TradeOffer offer) {
        if (!canUseTurnActions()) {
            logBlockedTurnAction();
            return false;
        }

        try {
            tradeService.executeTrade(gameState, offer);
            log(gameState.getCurrentPlayer().getName() + " melakukan pertukaran.");
            refreshGameView();
            return true;
        } catch (IllegalArgumentException exception) {
            log("Pertukaran gagal: " + exception.getMessage());
            return false;
        }
    }

    public ExperimentCard buyExperimentCard() {
        if (!canUseTurnActions()) {
            logBlockedTurnAction();
            return null;
        }

        if (gameState.getDeck().remainingCards() <= 0) {
            log("Deck kartu pembangunan kosong atau belum diinisialisasi.");
            return null;
        }

        try {
            ExperimentCard card = cardService.drawCard(gameState.getCurrentPlayer());
            if (card == null) {
                log("Deck kartu pembangunan kosong atau belum diinisialisasi.");
                return null;
            }

            log(gameState.getCurrentPlayer().getName() + " membeli " + card.getCardName());
            refreshGameView();
            return card;
        } catch (IllegalArgumentException exception) {
            log(exception.getMessage());
            return null;
        }
    }

    public void playExperimentCard(int cardIndex) {
        playExperimentCard(cardIndex, null, true);
    }

    public void playExperimentCard(int cardIndex, ResourceType monopolyResource) {
        playExperimentCard(cardIndex, monopolyResource, false);
    }

    private void playExperimentCard(int cardIndex, ResourceType monopolyResource, boolean promptForMonopoly) {
        if (!canUseTurnActions()) {
            logBlockedTurnAction();
            return;
        }
        if (cardIndex < 0 || cardIndex >= gameState.getCurrentPlayer().getCards().size()) {
            log("Kartu tidak valid.");
            return;
        }

        ExperimentCard card = gameState.getCurrentPlayer().getCards().get(cardIndex);
        if (card instanceof MonopolyCard monopolyCard) {
            if (monopolyResource != null) {
                monopolyCard.selectResourceType(monopolyResource);
            } else if (promptForMonopoly) {
                ChoiceDialog<ResourceType> dialog = new ChoiceDialog<>(ResourceType.KAYU, ResourceType.values());
                dialog.setTitle("Monopoly");
                dialog.setHeaderText("Pilih jenis resource");
                dialog.setContentText("Resource:");
                if (dialog.showAndWait().isEmpty()) {
                    return;
                }
                monopolyCard.selectResourceType(dialog.getSelectedItem());
            } else {
                log("Monopoly membutuhkan pilihan resource.");
                return;
            }
        }

        try {
            cardService.playCard(cardIndex);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            log(exception.getMessage());
            return;
        }

        log(gameState.getCurrentPlayer().getName() + " memainkan " + card.getCardName());
        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Silahkan pilih tile untuk didatangi robber.");
        } else if (isRoadBuildingPhase()) {
            closeDialog();
            resetFreeRoadsBuilt();
            log("Road Building aktif. Pilih dua edge untuk membangun Pipa gratis.");
        }
        refreshGameView();
    }

    public List<Player> getStealablePlayers() {
        if (gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER) {
            return List.of();
        }
        return robberService.getStealablePlayers(gameState);
    }

    public void stealFromPlayer(Player source) {
        if (gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER) {
            log("Tidak ada hak mencuri resource saat ini.");
            return;
        }
        robberService.stealResource(gameState, source, gameState.getCurrentPlayer());
        finishRobberSequence();
        log(gameState.getCurrentPlayer().getName() + " mencuri 1 resource acak dari " + source.getName());
        refreshGameView();
    }

    public void skipRobberSteal() {
        finishRobberSequence();
        log("Fase mencuri dilewati.");
        refreshGameView();
    }

    public boolean isMovingRobber() {
        return gameState != null && gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER;
    }

    public DialogController showDialog(String fxmlPath) {
        return view.showDialog(fxmlPath);
    }

    public void closeDialog() {
        view.closeDialog();
    }

    public void log(String message) {
        view.log(message);
    }

    public GameStateImpl getGameState() {
        return gameState;
    }

    public BuildService getBuildService() {
        return buildService;
    }

    public RobberService getRobberService() {
        return robberService;
    }

    public boolean isInitialSetupWatchPostBuilt() {
        return initialSetupWatchPostBuilt;
    }

    public void setInitialSetupWatchPostBuilt(boolean built) {
        initialSetupWatchPostBuilt = built;
    }

    public void finishInitialSetupTurn() {
        secondsRemaining = 90;
        gameState.advanceToNextPlayer();
        initialSetupWatchPostBuilt = false;
        Player nextPlayer = gameState.getCurrentPlayer();
        refreshGameView();
        log(isInitialSetupPhase()
                ? "Giliran initial setup berpindah ke " + nextPlayer.getName()
                : "Initial setup selesai. " + nextPlayer.getName() + " menunggu lempar dadu.");
        showTurnTransitionForCurrentPlayer();
    }

    public void showBuildConfirmation(String assetName, Runnable onConfirm) {
        DialogController controller = view.showDialog("dialogs/BuildConfirmDialog.fxml");
        if (controller instanceof BuildConfirmController confirmController) {
            confirmController.setup(assetName, onConfirm);
        }
    }

    public void showTurnTransitionForCurrentPlayer() {
        Player currentPlayer = gameState.getCurrentPlayer();
        view.showTurnTransition(currentPlayer);
        scheduleBotStartAfterTransition(currentPlayer);
    }

    private void scheduleBotStartAfterTransition(Player player) {
        if (!(player instanceof Bot)) {
            return;
        }

        PauseTransition pause = new PauseTransition(Duration.seconds(1));
        pause.setOnFinished(event -> {
            if (gameState != null
                    && gameState.getTurnPhase() != TurnPhase.GAME_OVER
                    && gameState.getCurrentPlayer() == player) {
                closeDialog();
                startTurn();
            }
        });
        pause.play();
    }

    public void resetTurnTimer() {
        secondsRemaining = 90;
    }

    @Override
    public int incrementFreeRoadsBuilt() {
        freeRoadsBuilt++;
        return freeRoadsBuilt;
    }

    @Override
    public void resetFreeRoadsBuilt() {
        freeRoadsBuilt = 0;
    }

    private boolean isInitialSetupPhase() {
        return gameState != null && gameState.getTurnPhase() == TurnPhase.INITIAL_SETUP;
    }

    private boolean isRoadBuildingPhase() {
        return gameState != null && gameState.getTurnPhase() == TurnPhase.ROAD_BUILDING;
    }

    private boolean canUseTurnActions() {
        return gameState != null
                && gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER
                && gameState.getTurnPhase() != TurnPhase.ROAD_BUILDING;
    }

    private void logBlockedTurnAction() {
        if (gameState == null) {
            return;
        }
        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Selesaikan pemindahan Nimon terlebih dahulu.");
            return;
        }
        if (gameState.getTurnPhase() == TurnPhase.ROAD_BUILDING) {
            log("Selesaikan Road Building terlebih dahulu.");
        }
    }

    private void handleSevenRoll() {
        List<Player> playersRequiredToDiscard = robberService.getPlayersRequiredToDiscard(gameState);
        if (playersRequiredToDiscard.isEmpty()) {
            log("Robber beraksi, tidak ada resource pemain yang perlu dibuang.");
        } else {
            String playerNames = String.join(", ", playersRequiredToDiscard.stream()
                    .map(Player::getName)
                    .toList());
            log("Robber beraksi, resource " + playerNames + " akan dibuang secara acak.");
        }

        for (Player player : playersRequiredToDiscard) {
            int before = player.getAllResourceCount();
            robberService.discardForSeven(gameState, player);
            log(player.getName() + " membuang " + (before - player.getAllResourceCount())
                    + " resource secara acak.");
        }

        gameState.setTurnPhase(TurnPhase.MOVING_ROBBER);
        refreshGameView();
        log("Silahkan pilih tile untuk didatangi robber.");
    }

    private void finishRobberSequence() {
        gameState.setTurnPhase(TurnPhase.MAIN_PHASE);
    }

    private String describeRoll(DiceRoll roll) {
        return roll.getFirstDie() + " + " + roll.getSecondDie()
                + " = " + (roll.getFirstDie() + roll.getSecondDie());
    }
}
