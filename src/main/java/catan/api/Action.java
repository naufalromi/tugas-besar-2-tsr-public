package catan.api;

import catan.engine.GameEngine;

public interface Action {
    /**
     * Executes the action programmatically.
     *
     * @param gameEngine the game engine that owns game rules and state transitions
     */
    void execute(GameEngine gameEngine);
}
