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
    private static Stage stage;
    private static List<Player> pendingPlayers = new ArrayList<>();

    public static void setStage(Stage s) { stage = s; }
    public static Stage getStage() { return stage; }

    public static void setPendingPlayers(List<Player> players) {
        pendingPlayers = new ArrayList<>(players);
    }

    public static List<Player> consumePendingPlayers() {
        List<Player> players = pendingPlayers;
        pendingPlayers = new ArrayList<>();
        return players;
    }

    public static void switchScene(String fxmlFile) {
        try {
            String path = "/catan/fxml/" + fxmlFile;
            URL fxmlLocation = SceneManager.class.getResource(path);

            if (fxmlLocation == null) {
                throw new RuntimeException("Can't find FXML: " + path + "\n");
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();
            if (stage != null && stage.getScene() != null) {
                stage.getScene().setRoot(root);
            }
        } catch (IOException e) {
            System.err.println("Error when load FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
