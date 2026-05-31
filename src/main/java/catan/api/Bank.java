package catan.api;

import java.util.Map;

import catan.model.value.ResourceType;
public interface Bank {
    boolean hasResource(ResourceType type, int amount);
    void takeResource(ResourceType type, int amount);
    void returnResource(ResourceType type, int amount);
    void depositResource(ResourceType type, int amount);
    Map<ResourceType, Integer> getInventory();
}
