package catan.api;

import java.util.List;

import catan.model.value.ResourceType;

public interface Player {
    String getName();
    String getColor();
    int getVictoryPoint();
    int getPipesCount();
    int getResourceCount(ResourceType type);
    void addResource(ResourceType type, int amount);
    void removeResource(ResourceType type, int amount);
    void addVictoryPoint();
    void addPipe();
    int getAllResourceCount();
    List<ExperimentCard> getCards();
    void addCards(ExperimentCard card);
}