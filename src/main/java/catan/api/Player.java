package catan.api;

import catan.value.ResourceType;

public interface Player {
    String getName();
    String getColor();
    int getVictoryPoint();
    int getPipesCount();
    int getResourceCount(ResourceType type);
    void addResource(ResourceType type, int amount);
    void removeResource(ResourceType type, int amount);
    void addVictoryPoint();
}