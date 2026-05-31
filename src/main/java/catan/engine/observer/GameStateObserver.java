package catan.engine.observer;

import catan.model.state.GameStateImpl;

public interface GameStateObserver {
    void onGameStateChanged(GameStateImpl gameState);
}
