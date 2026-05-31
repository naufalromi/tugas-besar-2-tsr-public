package catan.model.action;

import catan.api.Action;
import catan.api.ExperimentCard;
import catan.controller.MainGameController;
import catan.model.card.MonopolyCard;
import catan.model.value.ResourceType;

public class PlayMonopolyCardAction implements Action {
    private final int cardIndex;
    private final ResourceType targetResource;

    public PlayMonopolyCardAction(int cardIndex, ResourceType targetResource) {
        this.cardIndex = cardIndex;
        this.targetResource = targetResource;
    }

    @Override
    public void execute(MainGameController controller) {
        ExperimentCard card = controller.getCurrentPlayer().getCards().get(cardIndex);
        
        if (card instanceof MonopolyCard monopolyCard) {
            monopolyCard.selectResourceType(targetResource);
        }
        
        // Pass the explicit player identity
        controller.getCardService().playCard(controller.getCurrentPlayer(), cardIndex);
        
        controller.log(controller.getCurrentPlayer().getName() + " memainkan Monopoly untuk " + targetResource);
        controller.updateAllUI();
    }
}