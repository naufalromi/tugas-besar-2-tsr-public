package catan.model.value;

import catan.api.Player;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class TradeOffer {
    private final Player sourcePlayer;
    private final Player targetPlayer;
    private final Map<ResourceType, Integer> offeredResources;
    private final Map<ResourceType, Integer> requestedResources;

    public TradeOffer(
            Player sourcePlayer,
            Player targetPlayer,
            Map<ResourceType, Integer> offeredResources,
            Map<ResourceType, Integer> requestedResources
    ) {
        if (sourcePlayer == null || targetPlayer == null) {
            throw new IllegalArgumentException("Pemain tidak boleh ada yang null!");
        }
        if (offeredResources == null || requestedResources == null) {
            throw new IllegalArgumentException("Daftar resource tawaran/permintaan tidak boleh null!");
        }

        this.sourcePlayer = sourcePlayer;
        this.targetPlayer = targetPlayer;
        this.offeredResources = Collections.unmodifiableMap(new EnumMap<>(offeredResources));
        this.requestedResources = Collections.unmodifiableMap(new EnumMap<>(requestedResources));
    }

    public Player getSourcePlayer() {
        return sourcePlayer;
    }

    public Player getTargetPlayer() {
        return targetPlayer;
    }

    public Map<ResourceType, Integer> getOfferedResources() {
        return offeredResources;
    }

    public Map<ResourceType, Integer> getRequestedResources() {
        return requestedResources;
    }

    public boolean isBankTrade() {
        return targetPlayer == null;
    }
}
