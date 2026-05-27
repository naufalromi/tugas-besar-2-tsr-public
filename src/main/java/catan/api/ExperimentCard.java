package catan.api;

public interface ExperimentCard {
    String getCardName();
    String getCardDescription();
    void applyEffect(GameState state, Player player);
}

