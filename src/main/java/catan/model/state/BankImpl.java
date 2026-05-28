package catan.model.state;

import catan.api.Bank;
import catan.model.value.ResourceType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class BankImpl implements Bank {
    private final Map<ResourceType, Integer> inventory = new EnumMap<>(ResourceType.class);

    public BankImpl() {
        for (ResourceType type : ResourceType.values()) {
            inventory.put(type, 19);
        }
    }

    @Override
    public boolean hasResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Jumlah pengecekan resource tidak boleh negatif!");
        }
        return inventory.getOrDefault(type, 0) >= amount;
    }

    @Override
    public void takeResource(ResourceType type, int amount) throws IllegalStateException {
        if (amount < 0) {
            throw new IllegalArgumentException("Jumlah pengambilan tidak boleh negatif!");
        }
        if (!hasResource(type, amount)) {
            throw new IllegalStateException("Bank kehabisan resource: " + type);
        }

        int current = inventory.get(type);
        inventory.put(type, current - amount);

        assert inventory.get(type) >= 0 : "Internal Error: Resource Bank menjadi negatif!";
    }

    @Override
    public void depositResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Jumlah deposit tidak boleh negatif!");
        }
        inventory.put(type, inventory.getOrDefault(type, 0) + amount);
    }
    public Map<ResourceType, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }
}