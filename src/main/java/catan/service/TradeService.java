package catan.service;

import catan.api.Bank;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.HarborTradeRule;
import catan.model.value.ResourceType;
import catan.model.value.TradeOffer;
import catan.model.value.TurnPhase;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class TradeService {
    private static final int BANK_TRADE_RATIO = 4;

    public void executeTrade(GameState state, TradeOffer offer){
        validateOffer(offer);
        validateNoSameResourceExchange(offer);

        if (offer.isBankTrade()) {
            if (state == null || state.getBank() == null) {
                throw new IllegalArgumentException("Bank trade requires game state with a bank.");
            }
            executeBankTrade(state, offer);
        } else {
            executePlayerTrade(state, offer);
        }
    }

    public TradeOffer createBankTradeOffer(
            Player source,
            ResourceType offeredResource,
            int offeredAmount,
            ResourceType requestedResource,
            int requestedAmount
    ) {
        return new TradeOffer(
                source,
                null,
                createResourceMap(offeredResource, offeredAmount),
                createResourceMap(requestedResource, requestedAmount)
        );
    }

    public TradeOffer createPlayerTradeOffer(
            GameState state,
            Player source,
            Player target,
            ResourceType offeredResource,
            int offeredAmount,
            ResourceType requestedResource,
            int requestedAmount
    ) {
        return createPlayerTradeOffer(
                state,
                source,
                target,
                createResourceMap(offeredResource, offeredAmount),
                createResourceMap(requestedResource, requestedAmount)
        );
    }

    TradeOffer createPlayerTradeOffer(
            GameState state,
            Player source,
            Player target,
            Map<ResourceType, Integer> offeredResources,
            Map<ResourceType, Integer> requestedResources
    ) {
        TradeOffer offer = new TradeOffer(source, target, offeredResources, requestedResources);
        validateOffer(offer);
        validatePlayerTrade(state, offer);
        return offer;
    }

    public List<Player> getPlayerTradeTargets(GameState state, ResourceType requestedResource, int requestedAmount) {
        return getPlayerTradeTargets(state, createResourceMap(requestedResource, requestedAmount));
    }

    public List<Player> getPlayerTradeTargets(GameState state, Map<ResourceType, Integer> requestedResources) {
        List<Player> targets = new ArrayList<>();
        if (!canUsePlayerTrade(state) || !isValidResourceMap(requestedResources)) {
            return targets;
        }

        Player activePlayer = state.getCurrentPlayer();
        for (Player player : state.getAllPlayers()) {
            if (player != activePlayer && playerHasResources(player, requestedResources)) {
                targets.add(player);
            }
        }

        return targets;
    }

    public boolean canUsePlayerTrade(GameState state) {
        return state != null && state.getTurnPhase() == TurnPhase.MAIN_PHASE;
    }

    public Map<ResourceType, Integer> getPlayerResourceCounts(Player player) {
        Map<ResourceType, Integer> counts = new EnumMap<>(ResourceType.class);
        for (ResourceType type : ResourceType.values()) {
            counts.put(type, player.getResourceCount(type));
        }
        return counts;
    }

    public List<Integer> getBankTradeRatios(GameState state, Player player, ResourceType offeredResource) {
        List<Integer> ratios = new ArrayList<>();
        ratios.add(BANK_TRADE_RATIO);
        if (player == null || offeredResource == null) {
            return ratios;
        }
        for (HarborTradeRule rule : player.getHarborTradeRules()) {
            if (rule.appliableTo(offeredResource)) {
                addRatioIfAbsent(ratios, rule.getRatio());
            }
        }
        return ratios;
    }

    private void executeBankTrade(GameState state, TradeOffer offer) {
        Bank bank = state.getBank();
        Player source = offer.getSourcePlayer();
        Map<ResourceType, Integer> offeredResources = offer.getOfferedResources();
        Map<ResourceType, Integer> requestedResources = offer.getRequestedResources();

        if (offeredResources.size() != 1) {
            throw new IllegalArgumentException("Bank trade must offer exactly one resource type.");
        }

        ResourceType offeredResource = offeredResources.keySet().iterator().next();
        List<Integer> bankTradeRatios = getBankTradeRatios(state, source, offeredResource);
        int offeredTotal = totalAmount(offeredResources);
        int requestedTotal = totalAmount(requestedResources);
        if (offeredTotal % requestedTotal != 0 || !bankTradeRatios.contains(offeredTotal / requestedTotal)) {
            throw new IllegalArgumentException("Bank trade ratio must be one of " + formatRatios(bankTradeRatios) + ".");
        }

        validatePlayerHasResources(source, offeredResources, "Player does not have enough resources.");
        validateBankHasResources(bank, requestedResources);

        BankService bankService = new BankService(bank);
        discardResources(bankService, source, offeredResources);
        receiveResources(bankService, source, requestedResources);
    }

    private void executePlayerTrade(GameState state, TradeOffer offer) {
        validatePlayerTrade(state, offer);

        Player source = offer.getSourcePlayer();
        Player target = offer.getTargetPlayer();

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

    private boolean isValidResourceMap(Map<ResourceType, Integer> resources) {
        if (resources == null || resources.isEmpty()) {
            return false;
        }

        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                return false;
            }
        }

        return true;
    }

    private void validatePlayerTrade(GameState state, TradeOffer offer) {
        Player source = offer.getSourcePlayer();
        Player target = offer.getTargetPlayer();

        if (!canUsePlayerTrade(state)) {
            throw new IllegalArgumentException("Trade antar pemain hanya bisa dilakukan setelah lempar dadu.");
        }
        if (target == null) {
            throw new IllegalArgumentException("Target barter harus dipilih.");
        }
        if (source == target) {
            throw new IllegalArgumentException("Tidak bisa barter dengan diri sendiri.");
        }
        Player activePlayer = state.getCurrentPlayer();
        if (activePlayer == null) {
            throw new IllegalArgumentException("Barter membutuhkan pemain aktif.");
        }
        if (source != activePlayer && target != activePlayer) {
            throw new IllegalArgumentException("Barter harus melibatkan pemain aktif.");
        }

        validateNoSameResourceExchange(offer);
        validatePlayerHasResources(source, offer.getOfferedResources(), "Pemain pemberi tidak punya resource yang cukup.");
        validatePlayerHasResources(target, offer.getRequestedResources(), "Pemain target tidak punya resource yang cukup.");
    }

    private void validateNoSameResourceExchange(TradeOffer offer) {
        for (ResourceType type : offer.getOfferedResources().keySet()) {
            if (offer.getRequestedResources().containsKey(type)) {
                throw new IllegalArgumentException("Tidak boleh menukar resource sejenis.");
            }
        }
    }

    private void validatePlayerHasResources(Player player, Map<ResourceType, Integer> resources, String message) {
        if (player == null) {
            throw new IllegalArgumentException(message);
        }
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (player.getResourceCount(entry.getKey()) < entry.getValue()) {
                throw new IllegalArgumentException(message);
            }
        }
    }

    private boolean playerHasResources(Player player, Map<ResourceType, Integer> resources) {
        if (player == null || !isValidResourceMap(resources)) {
            return false;
        }

        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (player.getResourceCount(entry.getKey()) < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    private Map<ResourceType, Integer> createResourceMap(ResourceType type, int amount) {
        if (type == null) {
            throw new IllegalArgumentException("Resource tidak valid.");
        }
        Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);
        resources.put(type, amount);
        return resources;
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

    private void discardResources(BankService bankService, Player player, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            bankService.discardResource(player, entry.getKey(), entry.getValue());
        }
    }

    private void receiveResources(BankService bankService, Player player, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            bankService.receiveResource(player, entry.getKey(), entry.getValue());
        }
    }

    private int totalAmount(Map<ResourceType, Integer> resources) {
        return resources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private void addRatioIfAbsent(List<Integer> ratios, int ratio) {
        if (!ratios.contains(ratio)) {
            ratios.add(ratio);
        }
    }

    private String formatRatios(List<Integer> ratios) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < ratios.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(ratios.get(i)).append(":1");
        }
        return builder.toString();
    }
}
