package catan.util;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class GameSnap {
    public String version;
    public LocalDateTime timestamp;
    public List<TileSnap> mapConfig;
    public List<HarborSnap> harbors;
    public TileCoordinateSnap robberPosition;
    public List<PlayerSnap> players;
    public int currentPlayerIndex;
    public String turnPhase;
    public long remainingTurnTimeMs;
    public int initialSetupTurnsCompleted;
    public String longestRoadHolderName;
    public String largestArmyHolderName;
    public boolean experimentCardPlayedThisTurn;
    public Map<String, Integer> bankResources;
    public int remainingDeckCards;
    public List<String> remainingDeckCardClassNames;

    public static class TileSnap {
        public int col;
        public int row;
        public String terrainType;
        public int tokenValue;
    }

    public static class TileCoordinateSnap {
        public int col;
        public int row;
    }

    public static class PlayerSnap {
        public String name;
        public String color;
        public int victoryPoints;
        public int playedKnightCount;
        public Map<String, Integer> resources;
        public int developmentCardsCount;
        public List<String> specialCards;
        public List<String> playedCardClassNames;
        public List<Integer> settlementNodeIds;
        public List<Integer> cityNodeIds;
        public List<String> roadEdgeIds;
    }

    public static class HarborSnap {
        public String resourceType;  // null for generic harbors
        public int ratio;            // 2 or 3
        public int tileCol;
        public int tileRow;
    }
}
