package catan.controller;

import catan.api.MapGeneratorPlugin;
import catan.api.Player;
import catan.model.state.PlayerImpl;
import catan.util.SceneManager;
import catan.service.PluginService;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.stage.FileChooser;

import java.util.*;
import java.io.File;

public class SetupController {
    @FXML private VBox playerInputsContainer;
    @FXML private ComboBox<String> playerCountCombo;
    @FXML private Label errorLabel;

    private final String[] availableColors = {
            "#d72638", // red
            "#247ba0", // blue
            "#7b2cbf", // purple
            "#f77f00"  // orange
    };
    private List<TextField> playerNameFields = new ArrayList<>();
    private Map<Integer, String> selectedColors = new HashMap<>();
    private PluginService pluginService = new PluginService();
    private MapGeneratorPlugin mapGenerator;
    
    private List<Class<? extends catan.api.Bot>> loadedBots = new ArrayList<>();

    @FXML
    public void initialize() {
        playerCountCombo.getItems().addAll("3 Players", "4 Players");
        playerCountCombo.setOnAction(e -> {
            String selection = playerCountCombo.getValue();
            if (selection != null) {
                int count = Integer.parseInt(selection.split(" ")[0]);
                generatePlayerInputs(count);
                errorLabel.setText("");
            }
        });
        playerCountCombo.getSelectionModel().select(0);
        generatePlayerInputs(3);
    }

    private void generatePlayerInputs(int count) {
        playerInputsContainer.getChildren().clear();
        selectedColors.clear();
        playerNameFields.clear();

        for (int i = 0; i < count; i++) {
            final int playerIndex = i;
            selectedColors.put(playerIndex, availableColors[i]);

            HBox row = new HBox(15);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            TextField nameField = new TextField();
            nameField.setPromptText("Player " + (i + 1) + " Name");
            nameField.setPrefWidth(200);

            nameField.setOnKeyTyped(e -> errorLabel.setText(""));
            playerNameFields.add(nameField);

            HBox colorPicker = new HBox(8);
            for (String colorHex : availableColors) {
                Circle circle = new Circle(10, Color.web(colorHex));
                circle.setStrokeWidth(2);
                circle.setCursor(Cursor.HAND);

                if (colorHex.equals(availableColors[i])) {
                    circle.setStroke(Color.BLACK);
                } else {
                    circle.setStroke(Color.TRANSPARENT);
                }

                circle.setOnMouseClicked(e -> {
                    selectedColors.put(playerIndex, colorHex);
                    for (Node node : colorPicker.getChildren()) {
                        ((Circle) node).setStroke(Color.TRANSPARENT);
                    }
                    circle.setStroke(Color.BLACK);
                    errorLabel.setText("");
                });

                colorPicker.getChildren().add(circle);
            }

            row.getChildren().addAll(nameField, colorPicker);
            playerInputsContainer.getChildren().add(row);
        }
    }

    @FXML
    private void handleLoadMapPlugin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose map plugin file");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JAR Files", "*.jar")
        );
        File selectedfile = fileChooser.showOpenDialog(null);
        if (selectedfile != null) {
            System.out.println("Success to select file: " + selectedfile.getName());
            try {
                mapGenerator = pluginService.loadMapPlugin(selectedfile);
                errorLabel.setTextFill(Color.GREEN);
                errorLabel.setText("Map plugin loaded successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setTextFill(Color.RED);
                errorLabel.setText("Error loading map: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleLoadBotPlugin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose bot plugin file");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JAR Files", "*.jar")
        );
        File selectedfile = fileChooser.showOpenDialog(null);
        if (selectedfile != null) {
            try {
                loadedBots.add(pluginService.loadBotPlugin(selectedfile));
                errorLabel.setTextFill(Color.GREEN);
                errorLabel.setText("Bot loaded! Total bots in lobby: " + loadedBots.size());
            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setTextFill(Color.RED);
                errorLabel.setText("Error loading bot: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleStartGame() {
        errorLabel.setText("");

        if (playerNameFields.isEmpty()) {
            errorLabel.setText("Error: Player inputs are not loaded.");
            return;
        }

        boolean hasEmptyName = playerNameFields.stream()
                .map(TextField::getText)
                .map(String::trim)
                .anyMatch(String::isEmpty);
        if (hasEmptyName) {
            errorLabel.setText("Player name cannot be empty.");
            return;
        }

        long uniqueColorCount = selectedColors.values().stream().distinct().count();
        if (uniqueColorCount < selectedColors.size()) {
            errorLabel.setText("Players cannot choose the same color.");
            return;
        }

        List<Player> startingPlayers = new ArrayList<>();
        
        int numBots = Math.min(loadedBots.size(), playerNameFields.size());
    
        int firstBotIndex = playerNameFields.size() - numBots;

        for (int i = 0; i < playerNameFields.size(); i++) {
            String name = playerNameFields.get(i).getText().trim();
            String color = selectedColors.get(i);

            if (i >= firstBotIndex) {
                try {
                    int botListIndex = i - firstBotIndex;
                    Class<? extends catan.api.Bot> botClass = loadedBots.get(botListIndex);
                    
                    Player botPlayer = botClass.getDeclaredConstructor(String.class, String.class)
                                               .newInstance(name + " (BOT)", color);
                    startingPlayers.add(botPlayer);
                } catch (Exception e) {
                    errorLabel.setText("Failed to initialize bot instance!");
                    return;
                }
            } else {
                startingPlayers.add(new PlayerImpl(name, color));
            }
        }

        MainGameController mainController = SceneManager.getInstance().switchScene("Game.fxml");

        if (mainController != null) {
            mainController.initializeGame(startingPlayers, mapGenerator);
            System.out.println("Memulai game dengan " + startingPlayers.size() + " pemain!");
        }
        
        loadedBots.clear();
    }
}