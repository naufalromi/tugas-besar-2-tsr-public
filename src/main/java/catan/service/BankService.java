package catan.service;

import catan.api.Bank;
import catan.api.Player;
import catan.model.value.ResourceType;

public class BankService {
    private final Bank bank;

    public BankService(Bank bank) {
        if (bank == null) {
            throw new IllegalArgumentException("Bank cannot be null.");
        }
        this.bank = bank;
    }

    public void receiveResource(Player player, ResourceType resource) {
        receiveResource(player, resource, 1);
    }

    public void receiveResource(Player player, ResourceType resource, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        bank.takeResource(resource, amount);
        player.addResource(resource, amount);
    }

    public void discardResource(Player player, ResourceType resource) {
        discardResource(player, resource, 1);
    }

    public void discardResource(Player player, ResourceType resource, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (player.getResourceCount(resource) < amount) {
            throw new IllegalArgumentException("Player does not have enough resources.");
        }

        player.removeResource(resource, amount);
        bank.returnResource(resource, amount);
    }
}
