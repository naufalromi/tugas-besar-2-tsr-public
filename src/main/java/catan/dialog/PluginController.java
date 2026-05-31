package catan.dialog;

import java.io.File;

import catan.engine.GameEngine;
import catan.model.state.GameStateImpl;
import catan.service.PluginService;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class PluginController {

    private GameEngine gameEngine;

    private GameStateImpl gameState; 
    private PluginService pluginService = new PluginService();
    public PluginController(GameEngine gameEngine) {
        if (gameEngine == null) {
            throw new IllegalArgumentException("GameEngine cannot be null when initializing PluginController");
        }
        this.gameEngine = gameEngine;
    }

    public void handleLoadPluginButton(Window window) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Plugin JAR");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JAR Files", "*.jar"));
        
        File selectedFile = fileChooser.showOpenDialog(window);
        
        if (selectedFile != null) {
            try {
                DialogController controller = gameEngine.showDialog("dialogs/PluginCountDialog.fxml");
                if (controller instanceof PluginCountController pluginCountController) {
                    pluginCountController.setup(selectedFile, gameEngine.getGameState());
                }
                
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