package catan.api;

import catan.model.value.ResourceType;

import java.util.Map;

public interface Player {
    String getName();
    String getColor();
    int getVictoryPoint();
    int getPipesCount();
    int getResourceCount(ResourceType type);
    Map<ResourceType, Integer> getAllResources();
    void addResource(ResourceType type, int amount);
    void removeResource(ResourceType type, int amount);
    void addVictoryPoint(int amount);
    void removeVictoryPoint(int amount);
}