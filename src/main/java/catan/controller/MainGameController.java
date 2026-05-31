package catan.controller;

import catan.api.ExperimentCard;
import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.dialog.BuildConfirmController;
import catan.dialog.DialogController;
import catan.dialog.TurnTransitionController;
import catan.exceptions.MoneyNotInsufficient;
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
import catan.util.SceneManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainGameController {

    @FXML private BoardController boardController;
    @FXML private SidebarController sidebarController;
    @FXML private BottomBarController bottomBarController;
    @FXML private javafx.scene.Node bottomBar;
    @FXML private AnchorPane overlayLayer;

    private GameStateImpl gameState;
    private final DiceService diceService = new DiceService();
    private MapGeneratorPlugin mapGenerator;
    private CardService cardService;
    private final RobberService robberService = new RobberService();
    private final TradeService tradeService = new TradeService();
    private VictoryService victoryService;
    private BuildService buildService;
    private ResourceProductionService resourceProductionService;
    private int secondsRemaining = 90;
    private Timeline timeline;
    private boolean initialSetupWatchPostBuilt;
    private long gameStartTime;
    private int freeRoadsBuilt = 0;

    @FXML
    public void initialize() {
        if (boardController != null) boardController.setMainController(this);
        if (sidebarController != null) sidebarController.setMainController(this);
        if (bottomBarController != null) bottomBarController.setMainController(this);

        initializeGame(null, null);
    }

    public void debugSkipInitialSetup() {
        if (gameState != null) {

            for (Player player : gameState.getAllPlayers()) {
                player.addResource(ResourceType.KAYU, 10);
                player.addResource(ResourceType.BATUBATA, 10);
                player.addResource(ResourceType.GANDUM, 10);
                player.addResource(ResourceType.BIJIH, 10);
                player.addResource(ResourceType.BANANA, 10);
            }

            updateAllUI();
            log("[DEBUG MODE] Initial setup di-skip. Semua pemain mendapat modal 10 tiap resource!");
        }
    }

    public void initializeGame(List<Player> players, MapGeneratorPlugin mapgen) {
        if (players == null || players.isEmpty()) {
            players = createDefaultPlayers();
        }
        if (mapgen == null) mapGenerator = new GenerateStandardBoard();
        else mapGenerator = mapgen;
        secondsRemaining = 90;
        initialSetupWatchPostBuilt = false;
        gameStartTime = System.currentTimeMillis();
        setupGameState(players);

        updateAllUI();
        bottomBarController.updateTimerLabel(secondsRemaining);
        log("Game dimulai! Giliran " + gameState.getCurrentPlayer().getName());
        setupTimer();
    }

    public void setGameState(GameStateImpl loadedGameState) {
        if (loadedGameState == null) {
            throw new IllegalArgumentException("Loaded GameState can't be null");
        }
        if (loadedGameState.getAllPlayers().isEmpty()) {
            throw new IllegalArgumentException("Loaded GameState must have at least one player");
        }

        gameState = loadedGameState;
        // if (bottomBarController != null) bottomBarController.setGameState(gameState);
        cardService = new CardService(gameState.getDeck(),gameState);
        buildService = new BuildService(gameState);
        victoryService = new VictoryService(cardService);
        resourceProductionService = new ResourceProductionService(
                gameState.getBoard(),
                gameState.getBank(),
                gameState.getAllPlayers()
        );

        secondsRemaining = 90;
        initialSetupWatchPostBuilt = false;
        updateAllUI();
        bottomBarController.updateTimerLabel(secondsRemaining);
        log("Game dimuat! Giliran " + gameState.getCurrentPlayer().getName());
        setupTimer();
    }

    private void setupGameState(List<Player> players) {
        // if (bottomBarController != null) bottomBarController.setGameState(gameState);
        gameState = new GameStateImpl(mapGenerator, DeckFactory.createDefaultDeck());
        cardService = new CardService(gameState.getDeck(),gameState);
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
        List<Player> defaultPlayers = new ArrayList<>();
        defaultPlayers.add(new PlayerImpl("Player 1", "#e74c3c"));
        defaultPlayers.add(new PlayerImpl("Player 2", "#3498db"));
        defaultPlayers.add(new PlayerImpl("Player 3", "#2ecc71"));
        return defaultPlayers;
    }

    private void setupTimer() {
        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (isInitialSetupPhase() || isRoadBuildingPhase()) {
                return;
            }
            secondsRemaining--;
            bottomBarController.updateTimerLabel(secondsRemaining);
            if (secondsRemaining <= 0) {
                handleEndTurn();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void updateAllUI() {
        Player currentPlayer = gameState.getCurrentPlayer();
        boardController.renderBoard(gameState.getBoard());
        sidebarController.refreshSidebar(gameState.getAllPlayers(), gameState.getCurrentPlayerIndex());
        bottomBarController.updateResourceBar(currentPlayer);
        updateBottomBarVisibility();
    }

    private void updateBottomBarVisibility() {
        if (bottomBar == null || gameState == null) {
            return;
        }

        boolean shouldShowBottomBar = !isInitialSetupPhase()
                && gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER
                && !isRoadBuildingPhase();
        bottomBar.setVisible(shouldShowBottomBar);
        bottomBar.setManaged(shouldShowBottomBar);
    }

    public void handleRollDice() {
        if (!canUseTurnActions()) {
            logBlockedTurnAction();
            return;
        }
        if (gameState.getTurnPhase() != TurnPhase.WAITING_FOR_DICE) {
            log("Dadu hanya bisa dilempar di awal giliran.");
            return;
        }
        showDialog("dialogs/RollDiceDialog.fxml");
    }

    public void handleEndTurn() {
        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Pindahkan Nimon terlebih dahulu.");
            return;
        }
        if (isRoadBuildingPhase()) {
            log("Selesaikan Road Building terlebih dahulu.");
            return;
        }
        if (isInitialSetupPhase()) {
            log("Initial setup: bangun 1 Pos Pantau lalu 1 Pipa untuk mengakhiri giliran.");
            return;
        }

        secondsRemaining = 90;
        gameState.advanceToNextPlayer();
        Player nextPlayer = gameState.getCurrentPlayer();
        updateAllUI();
        log("Giliran berpindah ke " + nextPlayer.getName());
        showTurnTransition(nextPlayer);
    }

   public void HandleDeclareWin() {
        if(!victoryService.VPSufficientToWin(getCurrentPlayer())){
            log("VP anda tidak cukup untuk menang");
            return;
        }
       if (timeline != null) {
           timeline.stop();
       }
       gameState.setTurnPhase(TurnPhase.GAME_OVER);
       updateAllUI();

       Player winner = victoryService.findWinner(gameState);

       if (winner == null || winner.getVictoryPoint() == 0) {
           winner = gameState.getCurrentPlayer();
       }

       long elapsedMillis = System.currentTimeMillis() - gameStartTime;
       long hours = (elapsedMillis / (1000 * 60 * 60)) % 24;
       long minutes = (elapsedMillis / (1000 * 60)) % 60;
       long seconds = (elapsedMillis / 1000) % 60;
       String playTimeString = String.format("%02d:%02d:%02d", hours, minutes, seconds);

       DialogController controller = showDialog("Result.fxml");
       if (controller instanceof ResultController resultController) {
           resultController.setupResult(gameState, winner, playTimeString);
       }
   }

    private void showTurnTransition(Player nextPlayer) {
        DialogController controller = showDialog("dialogs/TurnTransitionDialog.fxml");
        if (controller instanceof TurnTransitionController turnController) {
            turnController.setupNextPlayer(nextPlayer.getName(), nextPlayer.getColor());
        }
    }

    public DialogController showDialog(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/" + fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            DialogController validDialogController = null;

            if (controller instanceof DialogController dialogController) {
                dialogController.setMainController(this);
                validDialogController = dialogController;
            }

            overlayLayer.setMouseTransparent(false);
            overlayLayer.getChildren().clear();
            overlayLayer.getChildren().add(root);

            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);

            return validDialogController;

        } catch (IOException e) {
            System.err.println("Gagal memuat dialog: " + fxmlPath);
            e.printStackTrace();
            return null;
        }
    }

    public void closeDialog() {
        overlayLayer.getChildren().clear();
        overlayLayer.setMouseTransparent(true);
    }

    public void handleNodeClicked(int nodeId) {
        List<Node> nodes = gameState.getBoard().getNodes();
        if (nodeId < 0 || nodeId >= nodes.size()) {
            log("Node " + nodeId + " belum terhubung ke model board.");
            return;
        }

        Node node = nodes.get(nodeId);
        if (isInitialSetupPhase()) {
            handleInitialSetupNodeClicked(node, nodeId);
            return;
        }

        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Fase Nimon: pilih tile, bukan node bangunan.");
            return;
        }

        if (isRoadBuildingPhase()) {
            log("Mode Road Building: hanya bisa membangun Pipa.");
            return;
        }

        if (gameState.getTurnPhase() != TurnPhase.MAIN_PHASE) {
            log("Bangunan hanya bisa dibuat setelah lempar dadu.");
            return;
        }

        if (buildService.canBuildOnNode(node)){
            if (node.hasBuilding()) {
                showBuildConfirmation("Laboratorium", () -> {
                buildService.upgradeToLaboratory(node);
                log(gameState.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + nodeId);
                updateAllUI();
                });
                return; 
            }
            showBuildConfirmation("Pos Pantau", () -> {
                buildService.buildWatchPost(node);
                log(gameState.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + nodeId);
                updateAllUI();
            });
        }

    }

    private void handleInitialSetupNodeClicked(Node node, int nodeId) {
        if (initialSetupWatchPostBuilt) {
            log("Initial setup: Pos Pantau sudah dibangun. Sekarang bangun 1 Pipa.");
            return;
        }

        if (node.hasBuilding()) {
            log("Initial setup: Node " + nodeId + " sudah memiliki bangunan.");
            return;
        }

        showBuildConfirmation("Pos Pantau", () -> {
            buildService.buildWatchPost(node);
            initialSetupWatchPostBuilt = true;
            log(gameState.getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + nodeId);
            updateAllUI();
        });
    }

    public void handleEdgeClicked(int edgeId) {
        List<Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return;
        }
        Edge edge = edges.get(edgeId);
        if (isInitialSetupPhase()) {
            handleInitialSetupEdgeClicked(edge, edgeId);
            return;
        }

        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Fase Nimon: pilih tile, bukan pipa.");
            return;
        }

        if (isRoadBuildingPhase()) {
            handleRoadBuildingEdgeClicked(edge, edgeId);
            return;
        }

        if (gameState.getTurnPhase() != TurnPhase.MAIN_PHASE) {
            log("Pipa hanya bisa dibuat setelah lempar dadu.");
            return;
        }

        if (buildService.canBuildOnEdge(edge)) {
            showBuildConfirmation("Pipa", () -> {
                buildService.buildPipe(edge);
                log(gameState.getCurrentPlayer().getName() + " membangun Pipa di Edge " + edgeId);
                updateAllUI();
            });
        }

    }

    public void handleTileClicked(int tileId) {
        List<catan.model.graph.Tile> tiles = gameState.getBoard().getTiles();
        if (tileId < 0 || tileId >= tiles.size()) {
            log("Tile " + tileId + " belum terhubung ke model board.");
            return;
        }

        if (gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER) {
            return;
        }

        catan.model.graph.Tile destination = tiles.get(tileId);
        try {
            robberService.moveRobber(gameState, destination);
        } catch (IllegalArgumentException exception) {
            log("Nimon gagal dipindahkan: " + exception.getMessage());
            return;
        }

        updateAllUI();
        log("Nimon dipindahkan ke tile (" + destination.getCol() + ", " + destination.getRow() + ").");
        showDialog("dialogs/RobberDialog.fxml");
    }

    private void handleInitialSetupEdgeClicked(Edge edge, int edgeId) {
        if (!initialSetupWatchPostBuilt) {
            log("Initial setup: bangun Pos Pantau terlebih dahulu.");
            return;
        }

        if (!buildService.canBuildOnEdge(edge)) {
            log("Initial setup: Edge " + edgeId + " sudah memiliki Pipa.");
            return;
        }

        showBuildConfirmation("Pipa", () -> {
            buildService.buildPipe(edge);
            log(gameState.getCurrentPlayer().getName() + " membangun Pipa di Edge " + edgeId);
            updateAllUI();
            Platform.runLater(this::finishInitialSetupTurn);
        });
    }

    private void handleRoadBuildingEdgeClicked(Edge edge, int edgeId) {
        if (!buildService.canBuildOnEdge(edge)) {
            log("Mode Road Building: Edge " + edgeId + " sudah memiliki Pipa.");
            return;
        }

        showBuildConfirmation("Pipa", () -> {
            buildService.buildPipe(edge);
            freeRoadsBuilt++;
            log(gameState.getCurrentPlayer().getName() + " membangun Pipa gratis di Edge " + edgeId + " (" + freeRoadsBuilt + "/2)");
            if (freeRoadsBuilt >= 2) {
                gameState.setTurnPhase(TurnPhase.MAIN_PHASE);
                log("Road Building selesai. Kembali ke main phase.");
            } else {
                log("Silakan bangun Pipa gratis ke-2.");
            }
            updateAllUI();
        });
    }

    // Refactor sorry gw ganti public butuh buat bot cik
    public void finishInitialSetupTurn() {
        secondsRemaining = 90;
        gameState.advanceToNextPlayer();
        initialSetupWatchPostBuilt = false;

        Player nextPlayer = gameState.getCurrentPlayer();
        updateAllUI();

        if (isInitialSetupPhase()) {
            log("Giliran initial setup berpindah ke " + nextPlayer.getName());
        } else {
            log("Initial setup selesai. " + nextPlayer.getName() + " menunggu lempar dadu.");
        }

        showTurnTransition(nextPlayer);
    }

    private void showBuildConfirmation(String assetName, Runnable onConfirm) {
        DialogController controller = showDialog("dialogs/BuildConfirmDialog.fxml");
        if (controller instanceof BuildConfirmController confirmController) {
            confirmController.setup(assetName, () -> executeBuildAction(assetName, onConfirm));
        }
    }

    private void executeBuildAction(String assetName, Runnable action) {
        try {
            action.run();
        } catch (MoneyNotInsufficient exception) {
            log("Gagal membangun " + assetName + ": resource tidak cukup.");
        } catch (IllegalArgumentException exception) {
            log("Gagal membangun " + assetName + ": " + exception.getMessage());
        }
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

    public TradeOffer createBankTradeOffer(
            ResourceType offeredResource,
            int offeredAmount,
            ResourceType requestedResource,
            int requestedAmount
    ) {
        return tradeService.createBankTradeOffer(
                getCurrentPlayer(),
                offeredResource,
                offeredAmount,
                requestedResource,
                requestedAmount
        );
    }

    public TradeOffer createPlayerTradeOffer(
            Player source,
            Player target,
            ResourceType offeredResource,
            int offeredAmount,
            ResourceType requestedResource,
            int requestedAmount
    ) {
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
        DiceRoll roll = diceService.fixedRoll(firstDie, secondDie);
        log("Dadu manual: " + describeRoll(roll));
        return roll;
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
        updateAllUI();
    }

    public void startTurn() {
        updateAllUI();
        executeBotTurn();
    }

    public boolean executeTrade(TradeOffer offer) {
        try {
            if (!canUseTurnActions()) {
                logBlockedTurnAction();
                return false;
            }
            tradeService.executeTrade(gameState, offer);
            log(gameState.getCurrentPlayer().getName() + " melakukan pertukaran.");
            updateAllUI();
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

        ExperimentCard card = cardService.drawCard(gameState.getCurrentPlayer());
        if (card == null) {
            log("Deck kartu pembangunan kosong atau belum diinisialisasi.");
            return null;
        }

        log(gameState.getCurrentPlayer().getName() + " membeli " + card.getCardName());
        updateAllUI();
        return card;
    }

    public void playExperimentCard(int cardIndex) {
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
            ChoiceDialog<ResourceType> dialog = new ChoiceDialog<>(
                    ResourceType.KAYU,
                    ResourceType.values()
            );
            dialog.setTitle("Monopoly");
            dialog.setHeaderText("Pilih jenis resource");
            dialog.setContentText("Resource:");

            ResourceType selectedResourceType = dialog.showAndWait().get();
            monopolyCard.selectResourceType(selectedResourceType);
        }

        cardService.playCard(cardIndex);
        if (gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER) {
            log("Silahkan pilih tile untuk didatangi robber.");
        } else if (isRoadBuildingPhase()) {
            closeDialog();
            freeRoadsBuilt = 0;
            log("Road Building aktif. Pilih dua edge untuk membangun Pipa gratis.");
        }
        updateAllUI();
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
        updateAllUI();
    }

    public void skipRobberSteal() {
        finishRobberSequence();
        log("Fase mencuri dilewati.");
        updateAllUI();
    }

    public boolean isMovingRobber() {
        return gameState != null && gameState.getTurnPhase() == TurnPhase.MOVING_ROBBER;
    }

    public void log(String message) {
        if (sidebarController != null) {
            sidebarController.log(message);
        }
    }

    private String describeRoll(DiceRoll roll) {
        return roll.getFirstDie() + " + " + roll.getSecondDie()
                + " = " + (roll.getFirstDie() + roll.getSecondDie());
    }

    private boolean isInitialSetupPhase() {
        return gameState != null && gameState.getTurnPhase() == TurnPhase.INITIAL_SETUP;
    }
    public GameStateImpl getGameState() {
        return this.gameState;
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
            int discarded = before - player.getAllResourceCount();
            log(player.getName() + " membuang " + discarded + " resource secara acak.");
        }

        gameState.setTurnPhase(TurnPhase.MOVING_ROBBER);
        updateAllUI();
        log("Silahkan pilih tile untuk didatangi robber.");
    }

    private void finishRobberSequence() {
        gameState.setTurnPhase(TurnPhase.MAIN_PHASE);
    }

    // for bot actions
    public catan.service.BuildService getBuildService() {return this.buildService;}
    public catan.service.CardService getCardService() { return this.cardService; }
    public catan.service.RobberService getRobberService() { return this.robberService; }
    public void executeBotTurn() {
        if (gameState.getCurrentPlayer() instanceof catan.api.Bot bot) {
            
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
            pause.setOnFinished(e -> {
                
                catan.api.Action action = bot.takeTurn(gameState);
                action.execute(this);
                if (!(action instanceof catan.model.action.EndTurnAction) && 
                    !(action instanceof catan.model.action.EndInitialSetupAction)) {
                    executeBotTurn();
                }
            });
            pause.play();
        }
    }

}
