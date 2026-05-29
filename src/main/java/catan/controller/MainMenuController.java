package catan.controller;

import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.stage.FileChooser;

import java.io.File;

import catan.util.SceneManager;

public class MainMenuController {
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
        File selectedfile = fileChooser.showOpenDialog(null);

        if (selectedfile != null) {
            System.out.println("Success to select file: " + selectedfile.getName());
            // TODO: Panggil SaveLoad untuk membaca JSON dan me-restore GameState
            // TODO: Injection GameState yang ter-load ke dalam MainGameController
            SceneManager.getInstance().switchScene("Game.fxml");
        } else {
            System.out.println("Failed to select file");
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}