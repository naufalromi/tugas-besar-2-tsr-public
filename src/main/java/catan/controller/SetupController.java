package catan.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import java.util.*;

public class SetupController {
    @FXML private VBox playerInputsContainer;
    @FXML private ComboBox<String> playerCountCombo;

    private String[] availableColors = {"#e74c3c", "#3498db", "#f1c40f", "#ecf0f1"};
    private Map<Integer, String> selectedColors = new HashMap<>();

    @FXML
    public void initialize() {
        playerCountCombo.getItems().addAll("2 Players", "3 Players", "4 Players");
        generatePlayerInputs(3);
    }

    private void generatePlayerInputs(int count) {
        playerInputsContainer.getChildren().clear();
        for (int i = 0; i < count; i++) {
            HBox row = new HBox(15);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            TextField nameField = new TextField();
            nameField.setPromptText("Enter Name...");
            nameField.setPrefWidth(200);

            HBox colorPicker = new HBox(8);
            for (String colorHex : availableColors) {
                Circle circle = new Circle(10, Color.web(colorHex));
                circle.setStroke(Color.TRANSPARENT);
                circle.setStrokeWidth(2);

                circle.setOnMouseClicked(e -> {
                    colorPicker.getChildren().forEach(c -> ((Circle)c).setStroke(Color.TRANSPARENT));
                    circle.setStroke(Color.BLACK);
                });
                colorPicker.getChildren().add(circle);
            }

            row.getChildren().addAll(nameField, colorPicker);
            playerInputsContainer.getChildren().add(row);
        }
    }

    @FXML
    private void handleStartGame() {
        catan.util.SceneManager.switchScene("Game.fxml");
    }
}