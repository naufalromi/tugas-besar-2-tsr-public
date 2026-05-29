package catan.model.state;

import catan.api.Player;
import catan.api.ExperimentCard;
import catan.model.value.ResourceType;
import catan.model.asset.GameAsset;
import catan.model.asset.Building;
import catan.model.asset.Pipa;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

public class PlayerImpl implements Player {
    private final String name, color;
    private int victoryPoint = 0;
    private int pipesCount = 0;
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
    private final List<GameAsset> assets = new ArrayList<>();
    private final List<ExperimentCard> unplayedCards = new ArrayList<>();
    private final List<ExperimentCard> playedCards = new ArrayList<>();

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
    public int getVictoryPoint() { return victoryPoint; }

    public int getPipesCount() { return pipesCount; }

    @Override
    public int getResourceCount(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    @Override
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
            throw new IllegalArgumentException(name + " does not have enough " + type + " resource!");
        }
        resources.put(type, current - amount);
        assert resources.get(type) >= 0 : "Internal Error: Resource count for " + name + " leaked to negative!";
    }

    public void addPipe() {
        this.pipesCount++;
    }

    @Override
    public void addVictoryPoint(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Victory Point amount cannot be negative!");
        this.victoryPoint += amount;
    }

    @Override
    public void removeVictoryPoint(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Victory Point removal amount cannot be negative!");
        }
        if (this.victoryPoint < amount) {
            throw new IllegalStateException(name + " does not have enough Victory Points to remove!");
        }
        this.victoryPoint -= amount;
    }

    public void addExperimentCard(ExperimentCard card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null!");
        }
        unplayedCards.add(card);
    }

    public void playExperimentCard(ExperimentCard card) {
        if (!unplayedCards.contains(card)) {
            throw new IllegalStateException(name + " does not have this card in hand!");
        }
        unplayedCards.remove(card);
        playedCards.add(card);
    }

    public List<ExperimentCard> getUnplayedCards() {
        return Collections.unmodifiableList(unplayedCards);
    }

    public List<ExperimentCard> getPlayedCards() {
        return Collections.unmodifiableList(playedCards);
    }

    public int getPlayedKnightsCount() {
        return (int) playedCards.stream()
                .filter(card -> card.getCardName().toLowerCase().contains("knight"))
                .count();
    }

    public void addAsset(GameAsset asset) {
        if (asset == null) {
            throw new IllegalArgumentException("Asset cannot be null!");
        }

        assets.add(asset);
        syncLegacyState(asset);
    }

    public List<GameAsset> getAssets() {
        return Collections.unmodifiableList(assets);
    }

    private void syncLegacyState(GameAsset asset) {
        if (asset instanceof Pipa) {
            pipesCount++;
            return;
        }
        if (asset instanceof Building b) {
            victoryPoint += b.getVictoryPointValue();
        }
    }
}