package catan.model.state;

import catan.api.ExperimentCard;
import catan.api.Player;
import catan.model.value.ResourceType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PlayerImpl implements Player {
    private String name, color;
    private int victoryPoint = 0;
    private int pipesCount = 0;
    private Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
    private List<ExperimentCard> cards= new ArrayList<>();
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

    @Override
    public int getPipesCount() { return pipesCount; }

    @Override
    public int getResourceCount(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    @Override
    public void addResource(ResourceType type, int amount) {
        resources.put(type, resources.get(type) + amount);
    }

    @Override
    public void removeResource(ResourceType type, int amount) {
        int current = resources.get(type);
        if (current >= amount) resources.put(type, current - amount);
    }
    public void addPipe() { this.pipesCount++; }
    @Override
    public void addVictoryPoint() { this.victoryPoint++; }
    public int getAllResourceCount(){
        int count=0;
        for (ResourceType type : ResourceType.values()) {
            count+=resources.get(type);
        }
        return count;
    }
    public List<ExperimentCard> getCards() {
        return cards;
    }
     public void addCards(ExperimentCard card) {
        this.cards.add(card);
    }
}