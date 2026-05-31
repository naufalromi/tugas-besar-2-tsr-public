package catan.dialog;

import java.io.File;

import catan.model.state.GameStateImpl;
import catan.service.PluginService;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class PluginController {

    private GameStateImpl gameState; 
    private PluginService pluginService = new PluginService();
    public PluginController(GameStateImpl gameState) {
        if (gameState == null) {
            throw new IllegalArgumentException("GameState cannot be null when initializing PluginController");
        }
        this.gameState = gameState;
    }

    public void handleLoadPluginButton(Window window) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Plugin JAR");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
        
        File selectedFile = fileChooser.showOpenDialog(window);
        
        if (selectedFile != null) {
            try {
                pluginService.loadAndInjectCardPlugin(selectedFile, gameState);
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Plugin Loaded");
                alert.setContentText("The custom card has been added to the deck and shuffled!");
                alert.showAndWait();
                
            } catch (Throwable e) { 
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Loading Plugin");
                alert.setHeaderText("Failed to load JAR");
                alert.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
                alert.showAndWait();
            }
        }
    }
}