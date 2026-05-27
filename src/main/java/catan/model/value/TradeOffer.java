package catan.model.value;

import catan.api.Player;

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
        this.sourcePlayer = sourcePlayer;
        this.targetPlayer = targetPlayer;
        this.offeredResources = offeredResources;
        this.requestedResources = requestedResources;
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
        // Belum diimplementasikan.
        return false;
    }
}
