package catan.api;

public interface ExperimentCard {
    String getCardName();
    String getDescription();
    void applyEffect(GameState state, Player player);
}

