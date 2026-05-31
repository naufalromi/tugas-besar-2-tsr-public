package catan.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import catan.api.ExperimentCard;
import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.dialog.DialogController;
import catan.dialog.TurnTransitionController;
import catan.engine.GameEngine;
import catan.engine.GameView;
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
import catan.util.GameSnap;
import catan.util.JsonSaveStorage;
import catan.util.SaveLoadManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

public class MainGameController {
    @FXML private BoardController boardController;
    @FXML private SidebarController sidebarController;
    @FXML private BottomBarController bottomBarController;
    @FXML private javafx.scene.Node bottomBar;
    @FXML private AnchorPane overlayLayer;

    private GameEngine gameEngine;
    // Restored fields required by legacy controller logic
    private GameStateImpl gameState;
    private CardService cardService;
    private BuildService buildService;
    private VictoryService victoryService;
    private ResourceProductionService resourceProductionService;
    private final DiceService diceService = new DiceService();
    private final RobberService robberService = new RobberService();
    private final TradeService tradeService = new TradeService();
    private int secondsRemaining = 90;
    private Timeline timeline;
    private boolean initialSetupWatchPostBuilt;
    private long gameStartTime;

    @FXML
    public void initialize() {
        gameEngine = new GameEngine(new JavaFxGameView());
        gameEngine.addObserver(boardController);
        gameEngine.addObserver(sidebarController);
        gameEngine.addObserver(bottomBarController);

        if (boardController != null) {
            boardController.setGameEngine(gameEngine);
        }
        if (bottomBarController != null) {
            bottomBarController.setGameEngine(gameEngine);
        }

    }

    public void initializeGame(List<Player> players, MapGeneratorPlugin mapGenerator) {
        gameEngine.initializeGame(players, mapGenerator);
    }

    public void setGameState(GameStateImpl loadedGameState) {
        setGameState(loadedGameState, null);
    }

    public void setGameState(GameStateImpl loadedGameState, GameSnap snapshot) {
        if (loadedGameState == null) {
            throw new IllegalArgumentException("Loaded GameState can't be null");
        }
        if (loadedGameState.getAllPlayers().isEmpty()) {
            throw new IllegalArgumentException("Loaded GameState must have at least one player");
        }
        // Delegate game state to the engine so engine-side state and observers are consistent
        gameEngine.setGameState(loadedGameState);
        // Restore remaining time on engine if provided
        if (snapshot != null && snapshot.remainingTurnTimeMs > 0) {
            gameEngine.setRemainingTurnTimeMs(snapshot.remainingTurnTimeMs);
        }

        // keep local reference in controller for UI operations
        this.gameState = gameEngine.getGameState();
        updateAllUI();
        log("Game dimuat! Giliran " + gameState.getCurrentPlayer().getName());
    }

    private void closeDialog() {
        overlayLayer.getChildren().clear();
        overlayLayer.setMouseTransparent(true);
    }

    private DialogController showDialog(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/" + fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            DialogController dialogController = null;
            if (controller instanceof DialogController validController) {
                validController.setGameEngine(gameEngine);
                dialogController = validController;
            }

            overlayLayer.setMouseTransparent(false);
            overlayLayer.getChildren().setAll(root);
            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);
            return dialogController;
        } catch (IOException exception) {
            System.err.println("Gagal memuat dialog: " + fxmlPath);
            exception.printStackTrace();
            return null;
        }
    }

    private class JavaFxGameView implements GameView {
        @Override
        public DialogController showDialog(String fxmlPath) {
            return MainGameController.this.showDialog(fxmlPath);
        }

        @Override
        public void closeDialog() {
            MainGameController.this.closeDialog();
        }

        @Override
        public void log(String message) {
            if (sidebarController != null) {
                sidebarController.log(message);
            }
        }

        @Override
        public void updateTimerLabel(int secondsRemaining) {
            if (bottomBarController != null) {
                bottomBarController.updateTimerLabel(secondsRemaining);
            }
        }

        @Override
        public void setBottomBarVisible(boolean visible) {
            if (bottomBar == null) {
                return;
            }
            bottomBar.setVisible(visible);
            bottomBar.setManaged(visible);
        }

        @Override
        public void showTurnTransition(Player player) {
            DialogController controller = showDialog("dialogs/TurnTransitionDialog.fxml");
            if (controller instanceof TurnTransitionController turnController) {
                turnController.setupNextPlayer(player.getName(), player.getColor());
            }
        }

        @Override
        public void showResult(GameStateImpl gameState, Player winner, String playTime) {
            DialogController controller = showDialog("Result.fxml");
            if (controller instanceof ResultController resultController) {
                resultController.setupResult(gameState, winner, playTime);
            }
        }
    }

    private String describeRoll(DiceRoll roll) {
        return roll.getFirstDie() + " + " + roll.getSecondDie()
                + " = " + (roll.getFirstDie() + roll.getSecondDie());
    }

    public void log(String message) {
        if (sidebarController != null) sidebarController.log(message);
    }

    public void updateAllUI() {
        if (gameState == null) return;
        if (boardController != null) boardController.renderBoard(gameState.getBoard());
        if (sidebarController != null) sidebarController.refreshSidebar(gameState.getAllPlayers(), gameState.getCurrentPlayerIndex());
        if (bottomBarController != null) bottomBarController.updateResourceBar(gameState.getCurrentPlayer());
        updateBottomBarVisibility();
    }

    private void updateBottomBarVisibility() {
        if (bottomBar == null || gameState == null) return;
        boolean shouldShow = !isInitialSetupPhase()
                && gameState.getTurnPhase() != TurnPhase.MOVING_ROBBER
                && !isRoadBuildingPhase();
        bottomBar.setVisible(shouldShow);
        bottomBar.setManaged(shouldShow);
    }

    private void setupTimer() {
        if (timeline != null) {
            timeline.stop();
        }
        timeline = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> {
            if (isInitialSetupPhase() || isRoadBuildingPhase()) return;
            secondsRemaining--;
            if (bottomBarController != null) bottomBarController.updateTimerLabel(secondsRemaining);
            if (secondsRemaining <= 0) {
                // best-effort: advance turn if possible via gameEngine
                try {
                    gameEngine.handleEndTurn();
                } catch (Exception ignored) {
                }
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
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

    public void save(){
        GameSnap temp = gameState.createSnapshot(secondsRemaining * 1000L);
        try {
            SaveLoadManager manager = new SaveLoadManager(new JsonSaveStorage());
            Files.createDirectories(Paths.get("saves"));
            Path savePath = Paths.get("saves", "game_" + System.currentTimeMillis() + ".json");
            manager.save(temp, savePath);
            log("Game saved successfully to " + savePath.getFileName());
        } catch (IOException e) {
            log("Failed to save game: " + e.getMessage());
        }
    }
}
