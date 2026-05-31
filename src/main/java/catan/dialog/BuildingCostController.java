package catan.dialog;

import catan.engine.GameEngine;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class BuildingCostController implements DialogController {

    private GameEngine gameEngine;

    @Override
    public void setGameEngine(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @FXML
    private void handleClose(ActionEvent event) {
        if (gameEngine != null) {
            gameEngine.closeDialog();
        }
    }
}
