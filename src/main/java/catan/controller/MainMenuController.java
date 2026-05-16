package catan.controller;

import javafx.fxml.FXML;
import javafx.application.Platform;
import catan.util.SceneManager;

public class MainMenuController {

    @FXML
    private void handleNewGame() {
        SceneManager.switchScene("Setup.fxml");
    }

    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}
