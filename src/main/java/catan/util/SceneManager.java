package catan.util;

import catan.api.Player;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class SceneManager {
    private static SceneManager instance;
    private Stage stage;

    private SceneManager() {}

    public static synchronized SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setStage(Stage s) {
        this.stage = s;
    }

    public Stage getStage() {
        return stage;
    }

    public <T> T switchScene(String fxmlFile) {
        try {
            String path = "/catan/fxml/" + fxmlFile;
            URL fxmlLocation = getClass().getResource(path);

            if (fxmlLocation == null) {
                throw new RuntimeException("Can't find FXML: " + path);
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            if (stage != null && stage.getScene() != null) {
                stage.getScene().setRoot(root);
            }

            return loader.getController();

        } catch (IOException e) {
            System.err.println("Error when load FXML: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
