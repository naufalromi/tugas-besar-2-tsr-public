package catan.controller;

import catan.api.ExperimentCard;
import catan.api.Player;
import catan.dialog.DialogController;
import catan.dialog.TurnTransitionController;
import catan.model.graph.Edge;
import catan.model.graph.Node;
import catan.model.state.GameStateImpl;
import catan.model.state.PlayerImpl;
import catan.model.value.DiceRoll;
import catan.model.value.TradeOffer;
import catan.model.value.TurnPhase;
import catan.service.BuildService;
import catan.service.CardService;
import catan.service.DiceService;
import catan.service.ResourceProductionService;
import catan.service.RobberService;
import catan.service.TradeService;
import catan.util.SceneManager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainGameController {
    @FXML private BoardController boardController;
    @FXML private SidebarController sidebarController;
    @FXML private BottomBarController bottomBarController;
    @FXML private AnchorPane overlayLayer;

    private GameStateImpl gameState;
    private final DiceService diceService = new DiceService();
    private final CardService cardService = new CardService();
    private final RobberService robberService = new RobberService();
    private final TradeService tradeService = new TradeService();
    private BuildService buildService;
    private ResourceProductionService resourceProductionService;

    private int secondsRemaining = 90;
    private Timeline timeline;

    @FXML
    public void initialize() {
        if (boardController != null) boardController.setMainController(this);
        if (sidebarController != null) sidebarController.setMainController(this);
        if (bottomBarController != null) bottomBarController.setMainController(this);

        setupGameState();

        updateAllUI();
        log("Game dimulai! Giliran " + getCurrentPlayer().getName());

        setupTimer();
    }

    private void setupGameState() {
        gameState = new GameStateImpl();

        List<Player> configuredPlayers = SceneManager.consumePendingPlayers();
        if (configuredPlayers.isEmpty()) {
            configuredPlayers = createDefaultPlayers();
        }

        for (Player player : configuredPlayers) {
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
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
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
        Player currentPlayer = getCurrentPlayer();
        boardController.renderBoard(gameState.getBoard());
        sidebarController.refreshSidebar(gameState.getAllPlayers(), gameState.getCurrentPlayerIndex());
        bottomBarController.updateResourceBar(currentPlayer);
    }

    public void handleRollDice() {
        showDialog("dialogs/RollDiceDialog.fxml");
    }

    public void handleEndTurn() {
        secondsRemaining = 90;
        gameState.advanceToNextPlayer();
        Player nextPlayer = getCurrentPlayer();
        updateAllUI();
        log("Giliran berpindah ke " + nextPlayer.getName());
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

        buildService.buildWatchPost(nodes.get(nodeId));
        log(getCurrentPlayer().getName() + " membangun Pos Pantau di Node " + nodeId);
        updateAllUI();
    }

    public void handleEdgeClicked(int edgeId) {
        List<Edge> edges = gameState.getBoard().getEdges();
        if (edgeId < 0 || edgeId >= edges.size()) {
            log("Edge " + edgeId + " belum terhubung ke model board.");
            return;
        }

        buildService.buildPipe(edges.get(edgeId));
        log(getCurrentPlayer().getName() + " membangun Pipa di Edge " + edgeId);
        updateAllUI();
    }

    public Player getCurrentPlayer() {
        return gameState.getCurrentPlayer();
    }

    public List<Player> getPlayers() {
        return gameState.getAllPlayers();
    }

    public DiceRoll rollDice() {
        DiceRoll roll = diceService.roll();
        log("Hasil dadu: " + describeRoll(roll));
        return roll;
    }

    public DiceRoll fixedRoll(int firstDie, int secondDie) {
        DiceRoll roll = diceService.fixedRoll(firstDie, secondDie);
        log("Dadu manual: " + describeRoll(roll));
        return roll;
    }

    public void applyDiceRoll(DiceRoll roll) {
        if (roll == null) {
            return;
        }

        resourceProductionService.distributeResources(roll);
        updateAllUI();

        if (roll.triggersRobber()) {
            showDialog("dialogs/RobberDialog.fxml");
        }
    }

    public void startTurn() {
        gameState.setTurnPhase(TurnPhase.MAIN_ACTION);
    }

    public boolean executeTrade(TradeOffer offer) {
        try {
            tradeService.executeTrade(gameState, offer);
            log(getCurrentPlayer().getName() + " melakukan pertukaran.");
            updateAllUI();
            return true;
        } catch (IllegalArgumentException exception) {
            log("Pertukaran gagal: " + exception.getMessage());
            return false;
        }
    }

    public ExperimentCard buyExperimentCard() {
        if (gameState.getDeck().remainingCards() <= 0) {
            log("Deck kartu pembangunan kosong atau belum diinisialisasi.");
            return null;
        }

        ExperimentCard card = cardService.drawCard(gameState.getDeck(), getCurrentPlayer());
        if (card == null) {
            log("Deck kartu pembangunan kosong atau belum diinisialisasi.");
            return null;
        }

        log(getCurrentPlayer().getName() + " membeli " + card.getCardName());
        updateAllUI();
        return card;
    }

    public void playExperimentCard(int cardIndex) {
        if (cardIndex < 0 || cardIndex >= getCurrentPlayer().getCards().size()) {
            log("Kartu tidak valid.");
            return;
        }

        cardService.playCard(gameState, cardIndex);
        updateAllUI();
    }

    public List<Player> getStealablePlayers() {
        List<Player> targets = new ArrayList<>();
        Player currentPlayer = getCurrentPlayer();

        for (Player player : gameState.getAllPlayers()) {
            if (player != currentPlayer && player.getAllResourceCount() > 0) {
                targets.add(player);
            }
        }

        return targets;
    }

    public void stealFromPlayer(Player source) {
        robberService.stealResource(gameState, source, getCurrentPlayer());
        log(getCurrentPlayer().getName() + " mencoba mencuri dari " + source.getName());
        updateAllUI();
    }

    public void skipRobberSteal() {
        log("Fase mencuri dilewati.");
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
}