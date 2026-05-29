package catan.model.state;

import catan.api.Bank;
import catan.model.value.ResourceType;

import java.util.EnumMap;
import java.util.Map;

public class BankImpl implements Bank {
    private static final int INITIAL_RESOURCE_COUNT = 19;

    private final Map<ResourceType, Integer> inventory = new EnumMap<>(ResourceType.class);

    public BankImpl() {
        for (ResourceType type : ResourceType.values()) {
            inventory.put(type, INITIAL_RESOURCE_COUNT);
        }
    }

    @Override
    public boolean hasResource(ResourceType type, int amount) {
        if (amount < 0) {
            return false;
        }
        return inventory.getOrDefault(type, 0) >= amount;
    }

    @Override
    public void takeResource(ResourceType type, int amount) {
        if (!hasResource(type, amount)) {
            throw new IllegalArgumentException("Bank does not have enough " + type);
        }
        inventory.put(type, inventory.get(type) - amount);
    }

    @Override
    public void returnResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        inventory.put(type, inventory.getOrDefault(type, 0) + amount);
    }

    public Map<ResourceType, Integer> getInventory() {
        return inventory;
    }
}