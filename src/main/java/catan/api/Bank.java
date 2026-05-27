package catan.api;

import catan.value.ResourceType;
public interface Bank {
    boolean hasResource(ResourceType type, int amount);
    void takeResource(ResourceType type, int amount);
}
