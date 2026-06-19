package catan.api;

public interface Bot extends Player {
    /**
     * Called by the game engine to determine the bot's next move.
     *
     * @param state The current state of the game.
     * @return The Action the bot has decided to execute.
     */
    Action takeTurn(GameState state);
    void printSetupMetrics(GameState state);
}
