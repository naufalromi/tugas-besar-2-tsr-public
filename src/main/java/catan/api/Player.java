package catan.api;

import java.util.List;

import catan.model.asset.GameAsset;
import catan.model.asset.Building;
import catan.model.value.ResourceType;

public interface Player {
    String getName();
    String getColor();
    int getVictoryPoint();
    int getPipesCount();
    int getResourceCount(ResourceType type);
    default int getAllResourceCount() {
        int total = 0;
        for (ResourceType type : ResourceType.values()) {
            total += getResourceCount(type);
        }
        return total;
    }
    void addResource(ResourceType type, int amount);
    void removeResource(ResourceType type, int amount);
    void addVictoryPoint();
    void addPipe();
    List<ExperimentCard> getCards();
    void addCards(ExperimentCard card);
    ExperimentCard TakeCard(int cardIndex);
    public List<GameAsset> getAssets();
    List<Building> getBuildings(); 
}
