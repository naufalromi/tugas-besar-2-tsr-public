package catan.service;

import java.util.Random;

import catan.model.value.DiceRoll;

public class DiceService {
    private final Random random;

    public DiceService() {
        random=new Random();
    }
    public DiceRoll roll(){
        DiceRoll dice = new DiceRoll(random.nextInt(1,7),random.nextInt(1, 7));
        return dice;
    }
    public DiceRoll fixedRoll(int firstDie, int secondDie){
        DiceRoll dice = new DiceRoll(firstDie, secondDie);
        return dice;
    }
}
