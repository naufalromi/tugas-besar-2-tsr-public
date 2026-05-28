package catan.dialog;

import catan.controller.MainGameController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class BuildingCostController implements DialogController {

    private MainGameController mainController;

    @Override
    public void setMainController(MainGameController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void handleClose(ActionEvent event) {
        if (mainController != null) {
            mainController.closeDialog();
        }
    }
}