package catan.controller;

import catan.api.Player;
import catan.model.graph.Board;
import catan.model.state.PlayerImpl;
import catan.dialog.DialogController;
import catan.dialog.TurnTransitionController;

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

    // --- INJEKSI OTOMATIS JAVAFX ---
    @FXML private BoardController boardController;
    @FXML private SidebarController sidebarController;
    @FXML private BottomBarController bottomBarController;
    @FXML private AnchorPane overlayLayer;

    // --- DOMAIN LOGIC (Dummy Data) ---
    // TODO: Ganti data dummy ini dengan GameEngine milikmu nanti
    private Board gameBoard;
    private List<Player> players;
    private int currentPlayerIndex = 0;

    private int secondsRemaining = 90;
    private Timeline timeline;

    @FXML
    public void initialize() {
        // 1. Berikan referensi MainController ke semua sub-controller
        if (boardController != null) boardController.setMainController(this);
        if (sidebarController != null) sidebarController.setMainController(this);
        if (bottomBarController != null) bottomBarController.setMainController(this);

        // 2. Setup Data Permainan
        setupDummyData();

        // 3. Render UI Awal
        updateAllUI();
        sidebarController.log("Game dimulai! Giliran " + players.get(currentPlayerIndex).getName());

        // 4. Jalankan Timer
        setupTimer();
    }

    private void setupDummyData() {
        gameBoard = new Board();
        players = new ArrayList<>();
        players.add(new PlayerImpl("Kebin", "#e74c3c"));
        players.add(new PlayerImpl("Stewart", "#3498db"));
        players.add(new PlayerImpl("Gro", "#2ecc71"));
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
        Player currentPlayer = players.get(currentPlayerIndex);
        boardController.renderBoard(gameBoard);
        sidebarController.refreshSidebar(players, currentPlayerIndex);
        bottomBarController.updateResourceBar(currentPlayer);
    }

    // --- DELEGASI DARI BOTTOM BAR ---

    public void handleRollDice() {
        // Karena logika random dadu sudah kita taruh di RollDiceController,
        // kita cukup memunculkan pop-upnya saja di sini.
        showDialog("dialogs/RollDiceDialog.fxml");
    }

    public void handleEndTurn() {
        // 1. Reset timer
        secondsRemaining = 90;

        // 2. Pindah giliran ke pemain selanjutnya
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        Player nextPlayer = players.get(currentPlayerIndex);

        // 3. Update UI di background (akan tertutup oleh layar transisi)
        updateAllUI();
        sidebarController.log("Giliran berpindah ke " + nextPlayer.getName());

        // 4. Munculkan layar transisi penuh (Turn Transition)
        DialogController controller = showDialog("dialogs/TurnTransitionDialog.fxml");

        // 5. Suntikkan nama dan warna pemain ke layar transisi
        if (controller instanceof TurnTransitionController turnController) {
            turnController.setupNextPlayer(nextPlayer.getName(), nextPlayer.getColor());
        }
    }

    /**
     * Memuat dan menampilkan pop-up FXML ke dalam overlayLayer.
     * Mengembalikan DialogController agar bisa disuntik data tambahan jika perlu.
     */
    public DialogController showDialog(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/" + fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            DialogController validDialogController = null;

            // Menggunakan Java 16+ Pattern Matching for instanceof (Tanpa Casting!)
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

    // --- DELEGASI DARI BOARD ---

    public void handleNodeClicked(int nodeId) {
        Player currentPlayer = players.get(currentPlayerIndex);
        sidebarController.log(currentPlayer.getName() + " mengklik Node " + nodeId);
        // TODO: Panggil GameEngine.tryBuildSettlement(nodeId)
    }

    public void handleEdgeClicked(int edgeId) {
        Player currentPlayer = players.get(currentPlayerIndex);
        sidebarController.log(currentPlayer.getName() + " mengklik Edge " + edgeId);
        // TODO: Panggil GameEngine.tryBuildRoad(edgeId)
    }
}