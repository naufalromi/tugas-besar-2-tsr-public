package catan.model.state;

import catan.api.Player;
import catan.model.value.ResourceType;

import java.util.EnumMap;
import java.util.Map;

public class PlayerImpl implements Player {
    private String name, color;
    private int victoryPoint = 0;
    private int pipesCount = 0;
    private Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);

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
}