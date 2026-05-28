package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.ResourceType;

public class MonopolyCard implements ExperimentCard {
    private ResourceType selectedResourceType;
    public ResourceType getSelectedResourceType() {
        return selectedResourceType;
    }

    public void selectResourceType(ResourceType resourceType) {
        // Belum diimplementasikan.
    }

    @Override
    public String getCardName() {
        // Belum diimplementasikan.
        return null;
    }

    @Override
    public String getDescription() {
        // Belum diimplementasikan.
        return null;
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        // Belum diimplementasikan.
    }
}
