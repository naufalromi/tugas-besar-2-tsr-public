package catan.api;

import java.util.List;

import catan.model.asset.GameAsset;
import catan.model.asset.Building;
import catan.model.value.HarborTradeRule;
import catan.model.value.ResourceType;

public interface Player {
    String getName();
    String getColor();
    int getVictoryPoint();
    int getPipesCount();
    int getPlayedKnightCount();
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
    void removeVictoryPoint();
    void addPipe();
    void addPlayedKnight();
    List<ExperimentCard> getCards();
    List<ExperimentCard> getPlayedCards();
    void addCards(ExperimentCard card);
    void addPlayedCard(ExperimentCard card);
    ExperimentCard takeCard(int cardIndex);
    void addAsset(GameAsset asset);
    void removeAsset(GameAsset asset);
    void addHarborTradeRule(HarborTradeRule rule);
    List<HarborTradeRule> getHarborTradeRules();
    public List<GameAsset> getAssets();
    List<Building> getBuildings(); 
    int LabCount();
    int posPantauCount();
}
