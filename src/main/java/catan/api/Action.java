package catan.api;

import catan.controller.MainGameController;

public interface Action {
    /**
     * Executes the action programmatically.
     * * @param gameController The main controller used to access game services directly.
     */
    void execute(MainGameController gameController);
}