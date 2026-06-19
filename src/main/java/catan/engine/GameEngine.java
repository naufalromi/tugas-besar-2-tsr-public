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
import catan.engine.state.TurnState;
import catan.engine.state.TurnStateContext;
import catan.engine.state.TurnStateFactory;
import catan.model.action.EndInitialSetupAction;
import catan.model.action.EndTurnAction;
import catan.model.card.DeckFactory;
import catan.model.card.MonopolyCard;
import catan.model.card.VictoryPointCard;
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

                if (!currentTurnState().shouldRunTurnTimer()) {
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
        // --- PENGECEKAN AUTO-WIN ---
        if (gameState != null && gameState.getTurnPhase() != TurnPhase.GAME_OVER) {
            for (Player p : gameState.getAllPlayers()) {
                if (victoryService.VPSufficientToWin(p)) {
                    handleAutoWin(p);
                    return;
                }
            }
        }
        // ---------------------------

        for (GameStateObserver observer : observers) {
            observer.onGameStateChanged(gameState);
        }
        view.setBottomBarVisible(gameState != null && currentTurnState().shouldShowBottomBar());
    }

    private void handleAutoWin(Player winner) {
        log(winner.getName() + " telah mencapai syarat Victory Points! Game berakhir otomatis...");

        // Print end-of-game metrics with explicit VP Card checking
        System.out.println("\n--- GAME OVER METRICS ---");
        for (Player p : gameState.getAllPlayers()) {
            int visibleVp = p.getVictoryPoint();
            int hiddenVp = 0;
            
            for (ExperimentCard card : p.getCards()) {
                if (card instanceof VictoryPointCard) {
                    hiddenVp++;
                }
            }
            
            int totalVp = visibleVp + hiddenVp;
            System.out.printf("Player: %s | Visible VP: %d | Hidden VP (Cards): %d | Total VP: %d | Total Resources: %d%n", 
                p.getName(), visibleVp, hiddenVp, totalVp, p.getAllResourceCount());
        }
        System.out.println("-------------------------\n");

        stopTimer();
        gameState.setTurnPhase(TurnPhase.GAME_OVER);
        refreshGameView();

        view.showResult(gameState, winner, formatPlayTime(System.currentTimeMillis() - gameStartTime));
    }

    public void handleDeclareWin() {
        if (!victoryService.VPSufficientToWin(getCurrentPlayer())) {
            log("vp anda tidak cukup untuk menang");
            return;
        }
        handleAutoWin(getCurrentPlayer());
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
        currentTurnState().handleRollDice();
    }

    public void handleEndTurn() {
        currentTurnState().handleEndTurn();
        resetTurnTimer();
        view.updateTimerLabel(secondsRemaining);
    }

    public void handleNodeClicked(int nodeId) {
        List<Node> nodes = gameState.getBoard().getNodes();
        if (nodeId < 0 || nodeId >= nodes.size()) {
            log("Node " + nodeId + " belum terhubung ke model board.");
            return;
        }
        currentTurnState().handleNodeClicked(nodes.get(nodeId), nodeId);
    }

    public void handleEdgeClicked(int edgeId) {
        List<Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return;
        }
        currentTurnState().handleEdgeClicked(edges.get(edgeId), edgeId);
    }

    public void handleTileClicked(int tileId) {
        List<catan.model.graph.Tile> tiles = gameState.getBoard().getTiles();
        if (tileId < 0 || tileId >= tiles.size()) {
            log("Tile " + tileId + " belum terhubung ke model board.");
            return;
        }
        currentTurnState().handleTileClicked(tiles.get(tileId), tileId);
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

        return currentTurnState().buildWatchPost(nodes.get(nodeId), nodeId);
    }

    public boolean buildPipe(int edgeId) {
        if (gameState == null) {
            return false;
        }

        List<catan.model.graph.Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return false;
        }

        return currentTurnState().buildPipe(edges.get(edgeId), edgeId);
    }

    public void upgradeToLaboratory(int nodeId) {
        if (gameState == null) {
            return;
        }

        List<catan.model.graph.Node> nodes = gameState.getBoard().getNodes();
        if (nodeId < 0 || nodeId >= nodes.size()) {
            log("Node " + nodeId + " belum terhubung ke model board.");
            return;
        }

        try {
            buildService.upgradeToLaboratory(nodes.get(nodeId));
            log(gameState.getCurrentPlayer().getName() + " membangun Laboratorium di Node " + nodeId);
            refreshGameView();
        } catch (Exception e) {
            log("Gagal membangun Laboratorium: " + e.getMessage());
        }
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
        TurnState state = currentTurnState();
        if (!state.canRollDice()) {
            state.handleRollDice();
            return null;
        }

        DiceRoll roll = diceService.roll();
        log("Hasil dadu: " + describeRoll(roll));
        return roll;
    }

    public DiceRoll fixedRoll(int firstDie, int secondDie) {
        TurnState state = currentTurnState();
        if (!state.canRollDice()) {
            state.handleRollDice();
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
        TurnState state = currentTurnState();
        if (!state.canRollDice()) {
            state.handleRollDice();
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
                || currentTurnState().isGameOver()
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
                || currentTurnState().isGameOver()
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
                || currentTurnState().isGameOver()
                || gameState.getCurrentPlayer() != actor;
    }

    public boolean executeTrade(TradeOffer offer) {
        if (!currentTurnState().canUseTurnActions()) {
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
        if (!currentTurnState().canUseTurnActions()) {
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

    public boolean hasPlayedExperimentCardThisTurn() {
        return gameState != null && gameState.hasPlayedExperimentCardThisTurn();
    }

    private void playExperimentCard(int cardIndex, ResourceType monopolyResource, boolean promptForMonopoly) {
        if (!currentTurnState().canUseTurnActions()) {
            logBlockedTurnAction();
            return;
        }
        if (cardIndex < 0 || cardIndex >= gameState.getCurrentPlayer().getCards().size()) {
            log("Kartu tidak valid.");
            return;
        }

        ExperimentCard card = gameState.getCurrentPlayer().getCards().get(cardIndex);
        if (card instanceof VictoryPointCard) {
            log("Kartu Poin Kemenangan dihitung otomatis dan tidak bisa dimainkan manual.");
            return;
        }
        if (gameState.hasPlayedExperimentCardThisTurn()) {
            log("Hanya bisa memainkan 1 kartu pembangunan dalam 1 giliran.");
            return;
        }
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

        gameState.setExperimentCardPlayedThisTurn(true);
        log(gameState.getCurrentPlayer().getName() + " memainkan " + card.getCardName());
        currentTurnState().afterExperimentCardPlayed();
        refreshGameView();
    }

    public List<Player> getStealablePlayers() {
        if (!currentTurnState().isMovingRobber()) {
            return List.of();
        }
        return robberService.getStealablePlayers(gameState);
    }

    public void stealFromPlayer(Player source) {
        if (!currentTurnState().isMovingRobber()) {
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
        return gameState != null && currentTurnState().isMovingRobber();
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

    @Override
    public void grantInitialSetupResources(Node node) {
        Player player = gameState.getCurrentPlayer();
        Map<ResourceType, Integer> resources = resourceProductionService.distributeInitialResources(player, node);
        if (resources.isEmpty()) {
            log("Sumber daya awal: " + player.getName()
                    + " tidak menerima resource dari Pos Pantau kedua.");
            return;
        }

        log("Sumber daya awal: " + player.getName()
                + " menerima " + describeResources(resources)
                + " dari Pos Pantau kedua.");
    }

    public void finishInitialSetupTurn() {
        secondsRemaining = 90;
        
        // Cek jika ini adalah akhir dari fase INITIAL_SETUP
        boolean wasInitialSetup = currentTurnState().isInitialSetup();
        
        gameState.advanceToNextPlayer();
        initialSetupWatchPostBuilt = false;
        Player nextPlayer = gameState.getCurrentPlayer();
        refreshGameView();
        
        // Jika setup selesai, cetak metrik untuk semua bot
        if (wasInitialSetup && !currentTurnState().isInitialSetup()) {
            log("Initial setup selesai. Mencetak metrik bot...");
            for (Player p : gameState.getAllPlayers()) {
                if (p instanceof catan.api.Bot bot) {
                    bot.printSetupMetrics(gameState);
                }
            }
        }

        log(currentTurnState().isInitialSetup()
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
                    && !currentTurnState().isGameOver()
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

    private TurnState currentTurnState() {
        return turnStateFactory.create(this);
    }

    private void logBlockedTurnAction() {
        if (gameState == null) {
            return;
        }

        String message = currentTurnState().getBlockedTurnActionMessage();
        if (!message.isBlank()) {
            log(message);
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

    private String describeResources(Map<ResourceType, Integer> resources) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            parts.add(entry.getValue() + " " + resourceDisplayName(entry.getKey()));
        }
        return String.join(" + ", parts);
    }

    private String resourceDisplayName(ResourceType resourceType) {
        return switch (resourceType) {
            case KAYU -> "Kayu";
            case BATUBATA -> "Batu Bata";
            case GANDUM -> "Gandum";
            case BIJIH -> "Bijih";
            case BANANA -> "Pisang";
        };
    }
}