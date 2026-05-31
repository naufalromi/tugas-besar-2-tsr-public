package catan.engine.state;

import catan.model.value.TurnPhase;

public class TurnStateFactory {
    public TurnState create(TurnStateContext context) {
        TurnPhase phase = context.getGameState().getTurnPhase();
        return switch (phase) {
            case INITIAL_SETUP -> new InitialSetupTurnState(context);
            case WAITING_FOR_DICE -> new WaitingForDiceTurnState(context);
            case MAIN_PHASE -> new MainPhaseTurnState(context);
            case MOVING_ROBBER -> new MovingRobberTurnState(context);
            case ROAD_BUILDING -> new RoadBuildingTurnState(context);
            case DISCARDING_CARDS -> new BlockedTurnState(context, "Selesaikan buang kartu terlebih dahulu.");
            case GAME_OVER -> new BlockedTurnState(context, "Game sudah selesai.", true);
        };
    }
}
