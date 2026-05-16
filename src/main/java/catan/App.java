package catan;
import catan.util.SceneManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class App extends Application{
    @Override
    public void start(Stage stage) throws Exception {
        SceneManager.setStage(stage);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/catan/fxml/MainMenu.fxml"));
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle("Banana Republic");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
