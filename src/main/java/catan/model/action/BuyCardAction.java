package catan.model.action;

import catan.api.Action;
import catan.api.ExperimentCard;
import catan.controller.MainGameController;

public class BuyCardAction implements Action {
    @Override
    public void execute(MainGameController controller) {
        ExperimentCard card = controller.getCardService().drawCard(controller.getCurrentPlayer());
        
        if (card != null) {
            controller.log(controller.getCurrentPlayer().getName() + " mendapatkan " + card.getCardName());
            controller.updateAllUI();
        }
    }
}