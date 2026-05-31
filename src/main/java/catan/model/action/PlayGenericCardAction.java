package catan.model.action;

import catan.api.Action;
import catan.api.ExperimentCard;
import catan.controller.MainGameController;

public class PlayGenericCardAction implements Action {
    private final int cardIndex;

    public PlayGenericCardAction(int cardIndex) {
        this.cardIndex = cardIndex;
    }

    @Override
    public void execute(MainGameController controller) {
        ExperimentCard card = controller.getCurrentPlayer().getCards().get(cardIndex);
    
        controller.getCardService().playCard(controller.getCurrentPlayer(), cardIndex);
        
        controller.log(controller.getCurrentPlayer().getName() + " memainkan kartu " + card.getCardName());
        controller.updateAllUI();
    }
}