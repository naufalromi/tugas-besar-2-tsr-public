package catan.util;

import java.util.List;
import java.util.Map;

public class GameSaveDTO {
    public String version;
    public long timestamp;
    public List<TileDTO> mapConfig;
    public TileCoordinateDTO robberPosition;
    public List<PlayerDTO> players;
    public int currentPlayerIndex;
    public String turnPhase;
    public long remainingTurnTimeMs;
    public Map<String, Integer> bankResources;
    public int remainingDeckCards;
}

class TileDTO {
    public int col;
    public int row;
    public String terrainType;
    public int tokenValue;
}

class TileCoordinateDTO {
    public int col;
    public int row;
}

class PlayerDTO {
    public String name;
    public String color;
    public int victoryPoints;
    public Map<String, Integer> resources;
    public int developmentCardsCount;
    public List<String> specialCards;
    public List<Integer> settlementNodeIds;
    public List<Integer> cityNodeIds;
    public List<String> roadEdgeIds;
}