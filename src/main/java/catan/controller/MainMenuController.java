package catan.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

import catan.model.state.GameStateImpl;
import catan.util.GameSnap;
import catan.util.JsonSaveStorage;
import catan.util.SaveLoadManager;
import catan.util.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.stage.FileChooser;

public class MainMenuController {
    @FXML
    public void initialize() {
        Platform.runLater(this::handleNewGame);
    }

    @FXML
    private void handleNewGame() {
        SceneManager.getInstance().switchScene("Setup.fxml");
    }

    @FXML
    private void handleLoadGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose save file");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        try {
            java.nio.file.Path savesDir = Paths.get("saves");
            if (!java.nio.file.Files.exists(savesDir)) {
                java.nio.file.Files.createDirectories(savesDir);
            }
            fileChooser.setInitialDirectory(savesDir.toFile());
        } catch (IOException e) {
            // fallback to user directory if we can't create the saves folder
            fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
        }
        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            try {
                SaveLoadManager manager = new SaveLoadManager(new JsonSaveStorage());
                GameSnap snapshot = manager.load(Paths.get(selectedFile.getAbsolutePath()));
                
                GameStateImpl restoredGameState = GameStateImpl.restoreFromSnapshot(snapshot);
                
                MainGameController mainGameController = SceneManager.getInstance().switchScene("Game.fxml");
                
                if (mainGameController != null) {
                    mainGameController.setGameState(restoredGameState, snapshot);
                    System.out.println("Game loaded successfully from: " + selectedFile.getName());
                } else {
                    System.err.println("Failed to get MainGameController");
                }
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Failed to load game: " + e.getMessage());
            }
        } else {
            System.out.println("No file selected");
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}
