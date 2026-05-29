package catan.service;

import catan.api.Bank;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.ResourceType;
import catan.model.value.TradeOffer;

import java.util.Map;

public class TradeService {
    private static final int BANK_TRADE_RATIO = 4;

    public void executeTrade(GameState state, TradeOffer offer){
        validateOffer(offer);

        if (offer.isBankTrade()) {
            if (state == null || state.getBank() == null) {
                throw new IllegalArgumentException("Bank trade requires game state with a bank.");
            }
            executeBankTrade(state.getBank(), offer);
        } else {
            executePlayerTrade(offer);
        }
    }

    private void executeBankTrade(Bank bank, TradeOffer offer) {
        Player source = offer.getSourcePlayer();
        Map<ResourceType, Integer> offeredResources = offer.getOfferedResources();
        Map<ResourceType, Integer> requestedResources = offer.getRequestedResources();

        int offeredTotal = totalAmount(offeredResources);
        int requestedTotal = totalAmount(requestedResources);
        if (offeredTotal != requestedTotal * BANK_TRADE_RATIO) {
            throw new IllegalArgumentException("Bank trade ratio must be 4:1.");
        }

        validatePlayerHasResources(source, offeredResources, "Player does not have enough resources.");
        validateBankHasResources(bank, requestedResources);

        removeResources(source, offeredResources);
        addResourcesToBank(bank, offeredResources);
        removeResourcesFromBank(bank, requestedResources);
        addResources(source, requestedResources);
    }

    private void executePlayerTrade(TradeOffer offer) {
        Player source = offer.getSourcePlayer();
        Player target = offer.getTargetPlayer();

        if (source == target) {
            throw new IllegalArgumentException("Cannot trade with yourself.");
        }

        validatePlayerHasResources(source, offer.getOfferedResources(), "Source player does not have enough resources.");
        validatePlayerHasResources(target, offer.getRequestedResources(), "Target player does not have enough resources.");

        removeResources(source, offer.getOfferedResources());
        removeResources(target, offer.getRequestedResources());
        addResources(target, offer.getOfferedResources());
        addResources(source, offer.getRequestedResources());
    }

    private void validateOffer(TradeOffer offer) {
        if (offer == null) {
            throw new IllegalArgumentException("Trade offer cannot be null.");
        }
        if (offer.getSourcePlayer() == null) {
            throw new IllegalArgumentException("Trade source player is required.");
        }
        validateResourceMap(offer.getOfferedResources(), "Offered resources are required.");
        validateResourceMap(offer.getRequestedResources(), "Requested resources are required.");
    }

    private void validateResourceMap(Map<ResourceType, Integer> resources, String emptyMessage) {
        if (resources == null || resources.isEmpty()) {
            throw new IllegalArgumentException(emptyMessage);
        }

        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Trade resources must have positive amounts.");
            }
        }
    }

    private void validatePlayerHasResources(Player player, Map<ResourceType, Integer> resources, String message) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (player.getResourceCount(entry.getKey()) < entry.getValue()) {
                throw new IllegalArgumentException(message);
            }
        }
    }

    private void validateBankHasResources(Bank bank, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (!bank.hasResource(entry.getKey(), entry.getValue())) {
                throw new IllegalArgumentException("Bank does not have enough resources.");
            }
        }
    }

    private void removeResources(Player player, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            player.removeResource(entry.getKey(), entry.getValue());
        }
    }

    private void addResources(Player player, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            player.addResource(entry.getKey(), entry.getValue());
        }
    }

    private void addResourcesToBank(Bank bank, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            bank.returnResource(entry.getKey(), entry.getValue());
        }
    }

    private void removeResourcesFromBank(Bank bank, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            bank.takeResource(entry.getKey(), entry.getValue());
        }
    }

    private int totalAmount(Map<ResourceType, Integer> resources) {
        return resources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }
}
