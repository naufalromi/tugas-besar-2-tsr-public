package catan.engine.state;

public class WaitingForDiceTurnState extends AbstractTurnState {
    public WaitingForDiceTurnState(TurnStateContext context) {
        super(context);
    }

    @Override
    public void handleRollDice() {
        context.showDialog("dialogs/RollDiceDialog.fxml");
    }

    @Override
    public boolean canRollDice() {
        return true;
    }

    @Override
    public boolean shouldRunTurnTimer() {
        return false;
    }
}
