package catan.api;

import catan.core.ResourceType;
public interface Bank {
    boolean hasResource(ResourceType type, int amount);
    void takeResource(ResourceType type, int amount);
}
