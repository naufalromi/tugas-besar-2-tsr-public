package catan.model.state;

import catan.api.Bank;
import catan.model.value.ResourceType;

import java.util.EnumMap;
import java.util.Map;

public class BankImpl implements Bank {
    private final Map<ResourceType, Integer> inventory = new EnumMap<>(ResourceType.class);

    @Override
    public boolean hasResource(ResourceType type, int amount) {
        // Belum diimplementasikan.
        return false;
    }

    @Override
    public void takeResource(ResourceType type, int amount) {
        // Belum diimplementasikan.
    }

    public void returnResource(ResourceType type, int amount) {
        // Belum diimplementasikan.
    }

    public Map<ResourceType, Integer> getInventory() {
        return inventory;
    }
}
