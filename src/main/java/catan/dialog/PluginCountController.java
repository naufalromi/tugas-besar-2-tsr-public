package catan.dialog;

import catan.engine.GameEngine;
import catan.model.state.GameStateImpl;
import catan.service.PluginService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import java.io.File;

public class PluginCountController implements DialogController {

    @FXML private TextField amountField;

    private GameEngine gameEngine;
    private File jarFile;
    private GameStateImpl gameState;
    private PluginService pluginService = new PluginService();

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }
    
    public void setup(File jarFile, GameStateImpl gameState) {
        this.jarFile = jarFile;
        this.gameState = gameState;
    }

    @FXML
    private void handleConfirmLoad(ActionEvent event) {
        try {
            int amount = Integer.parseInt(amountField.getText().trim());
            if (amount <= 0) {
                showError("Jumlah harus lebih dari 0!");
                return;
            }

            pluginService.loadAndInjectCardPlugin(jarFile, gameState, amount);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Plugin Loaded");
            alert.setContentText(amount + " kartu berhasil ditambahkan ke deck dan diacak!");
            alert.showAndWait();

            if (gameEngine != null) gameEngine.closeDialog();

        } catch (NumberFormatException e) {
            showError("Masukkan angka yang valid!");
        } catch (Throwable e) {
            showError(e.getMessage() != null ? e.getMessage() : e.toString());
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error Loading Plugin");
        alert.setHeaderText("Failed to load JAR");
        alert.setContentText(message);
        alert.showAndWait();
    }
}