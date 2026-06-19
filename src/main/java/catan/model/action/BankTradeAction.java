package catan.model.action;

import catan.api.Action;
import catan.engine.GameEngine;
import catan.model.value.TradeOffer;

public class BankTradeAction implements Action {
    private final TradeOffer offer;

    public BankTradeAction(TradeOffer offer) {
        this.offer = offer;
    }

    @Override
    public void execute(GameEngine gameEngine) {
        gameEngine.executeTrade(offer);
    }
}
