package catan.service;

import catan.model.value.DiceRoll;

public interface DiceService {
    DiceRoll roll();
    DiceRoll fixedRoll(int firstDie, int secondDie);
}
