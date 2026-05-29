package catan.model.value;

public class DiceRoll {
    private final int firstDie;
    private final int secondDie;

    public DiceRoll(int firstDie, int secondDie) {
        this.firstDie = firstDie;
        this.secondDie = secondDie;
    }

    public int getFirstDie() {
        return firstDie;
    }

    public int getSecondDie() {
        return secondDie;
    }

    public int getTotal() {
        return firstDie + secondDie;
    }

    public boolean triggersRobber() {
        return getTotal() == 7;
    }
}
