package catan.model.state;

import catan.api.Player;
import catan.model.value.ResourceType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PlayerImpl implements Player {
    private final String name, color;
    private int victoryPoint = 0;
    private int pipesCount = 0;
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);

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
        if (amount < 0) throw new IllegalArgumentException("Jumlah penambahan tidak boleh negatif!");
        resources.put(type, resources.get(type) + amount);
    }

    @Override
    public void removeResource(ResourceType type, int amount) throws IllegalArgumentException {
        if (amount < 0) throw new IllegalArgumentException("Jumlah pengurangan tidak boleh negatif!");
        int current = resources.get(type);
        if (current < amount) {
            throw new IllegalArgumentException(name + " tidak memiliki cukup resource " + type);
        }
        resources.put(type, current - amount);
        assert resources.get(type) >= 0 : "Internal Error: Resource " + name + " bocor menjadi negatif!";
    }

    public void addPipe() {
        this.pipesCount++;
    }

    @Override
    public void addVictoryPoint(int amount) {
        if (amount < 0) throw new IllegalArgumentException("VP tidak boleh negatif!");
        this.victoryPoint += amount;
    }
}