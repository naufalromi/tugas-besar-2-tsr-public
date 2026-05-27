package catan.service;

import catan.api.GameState;
import catan.model.value.TradeOffer;

public interface TradeService {
    void executeTrade(GameState state, TradeOffer offer);
}
