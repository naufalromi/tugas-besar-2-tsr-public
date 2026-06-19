package catan.model.state;

import catan.api.Player;
import catan.api.ExperimentCard;
import catan.model.value.ResourceType;
import catan.model.value.HarborTradeRule;
import catan.model.asset.GameAsset;
import catan.model.asset.Laboratorium;
import catan.model.asset.Building;
import catan.model.asset.Pipa;
import catan.model.asset.PosPantau;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

public class PlayerImpl implements Player {
    private final String name, color;
    private int victoryPoint = 0;
    private int pipesCount = 0;
    private int playedKnightCount = 0;
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
    private final List<GameAsset> assets = new ArrayList<>();
    private final List<HarborTradeRule> harborTradeRules = new ArrayList<>();
    private List<ExperimentCard> cards = new ArrayList<>();
    private List<ExperimentCard> playedCards = new ArrayList<>();

    public PlayerImpl(String name, String color) {
        this.name = name;
        this.color = color;
        for (ResourceType type : ResourceType.values()) {
            resources.put(type, 0);
        }
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getColor() { return color; }

    @Override
    public int getVictoryPoint() {
        int totalVP = victoryPoint;
        for (ExperimentCard card : cards) {
            if (card instanceof catan.model.card.VictoryPointCard) {
                totalVP += 1;
            }
        }
        return totalVP;
    }

    public int getPipesCount() { return pipesCount; }

    @Override
    public int getPlayedKnightCount() { return playedKnightCount; }

    @Override
    public int getResourceCount(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    public Map<ResourceType, Integer> getAllResources() {
        return Collections.unmodifiableMap(resources);
    }

    @Override
    public void addResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Addition amount cannot be negative!");
        }
        resources.put(type, resources.get(type) + amount);
    }

    @Override
    public void removeResource(ResourceType type, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Removal amount cannot be negative!");
        }
        int current = resources.get(type);
        if (current < amount) {
            throw new IllegalStateException("Not enough " + type + " to remove. Has " + current + ", needs " + amount);
        }
        resources.put(type, current - amount);
        assert resources.get(type) >= 0 : "Internal Error: Resource count for " + name + " leaked to negative!";
    }

    public void addPipe() {
        this.pipesCount++;
    }

    @Override
    public void addVictoryPoint() { this.victoryPoint++; }

    @Override
    public void removeVictoryPoint() {
        if (victoryPoint <= 0) {
            throw new IllegalStateException("Victory point cannot be negative!");
        }
        this.victoryPoint--;
    }

    @Override
    public void addPlayedKnight() { this.playedKnightCount++; }

    public void setPlayedKnightCount(int playedKnightCount) {
        if (playedKnightCount < 0) {
            throw new IllegalArgumentException("Played knight count cannot be negative!");
        }
        this.playedKnightCount = playedKnightCount;
    }

    public List<ExperimentCard> getCards() {
        return Collections.unmodifiableList(cards);
    }

    @Override
    public List<ExperimentCard> getPlayedCards() {
        return Collections.unmodifiableList(playedCards);
    }

    public void addCards(ExperimentCard card) {
        if (card != null) {
            this.cards.add(card);
        } else {
            throw new IllegalArgumentException("Card can't be null");
        }
    }

    @Override
    public void addPlayedCard(ExperimentCard card) {
        if (card != null) {
            this.playedCards.add(card);
        } else {
            throw new IllegalArgumentException("Card can't be null");
        }
    }

    public ExperimentCard takeCard(int cardIndex){
        return cards.remove(cardIndex);
    }
    @Override
    public void addAsset(GameAsset asset) {
        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null!");
        }

        assets.add(asset);
        syncStateOnAdd(asset);
    }
    @Override
    public void removeAsset(GameAsset asset) {
        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null!");
        }
        if (assets.remove(asset)) {
            syncStateOnRemove(asset);
        }
    }

    @Override
    public void addHarborTradeRule(HarborTradeRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("Harbor trade rule cannot be null!");
        }
        harborTradeRules.add(rule);
    }

    @Override
    public List<HarborTradeRule> getHarborTradeRules() {
        return Collections.unmodifiableList(harborTradeRules);
    }

    @Override
    public List<GameAsset> getAssets() {
        return Collections.unmodifiableList(assets);
    }
    @Override
    public List<Building> getBuildings() {
        List<Building> res = new ArrayList<>();
        for (GameAsset asset : assets) {
            if (asset instanceof Building b) {
                res.add(b);
            }
        }
        return Collections.unmodifiableList(res);
    }
    private void syncStateOnAdd(GameAsset asset) {
        if (asset instanceof Pipa) {
            pipesCount++;
        } else if (asset instanceof Building b) {
            victoryPoint += b.getVictoryPointValue();
        }
    }

    private void syncStateOnRemove(GameAsset asset) {
        if (asset instanceof Pipa) {
            pipesCount--;
        } else if (asset instanceof Building b) {
            victoryPoint -= b.getVictoryPointValue();
        }
    }
    @Override
    public int posPantauCount(){
        int count=0;
        for (GameAsset asset : assets) {
            if (asset instanceof PosPantau) {
                count++;
            }
        }
        return count;
    }
    @Override
    public int LabCount(){
        int count=0;
        for (GameAsset asset : assets) {
            if (asset instanceof Laboratorium) {
                count++;
            }
        }
        return count;
    }
}
