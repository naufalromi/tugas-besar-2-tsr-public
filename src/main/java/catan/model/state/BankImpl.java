package catan.model.state;

import catan.api.Bank;
import catan.model.value.ResourceType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class BankImpl implements Bank {
    private static final int INITIAL_RESOURCE_COUNT = 999999;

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
        if (amount < 0) {
            throw new IllegalArgumentException("Amount of resource can't be negative");
        }
        if (!hasResource(type, amount)) {
            throw new IllegalArgumentException("Bank is lack of resource " + type);
        }

        int current = inventory.get(type);
        inventory.put(type, current - amount);

        assert inventory.get(type) >= 0 : "Internal Error: Resource Bank is negative";
    }

    @Override
    public void depositResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Deposit can't be negative");
        }
        inventory.put(type, inventory.getOrDefault(type, 0) + amount);
    }

    @Override
    public void returnResource(ResourceType type, int amount) {
        depositResource(type, amount);
    }

    public Map<ResourceType, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }
}
