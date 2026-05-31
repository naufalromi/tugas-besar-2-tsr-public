package catan.service;

import catan.api.GameState;
import catan.api.Player;
import catan.model.graph.Node;
import catan.model.graph.Tile;
import catan.model.value.ResourceType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RobberService {
    private static final ResourceType[] RESOURCE_TYPES = ResourceType.values();

    public List<Player> getPlayersRequiredToDiscard(GameState state){
        List<Player> robbed=new ArrayList<>();
        for (Player player: state.getAllPlayers()) {
            if (player.getAllResourceCount() > 7) {
                robbed.add(player);
            }
        }
        return robbed;
    }

    public void discardForSeven(GameState state, Player player){
        if (state == null || state.getBank() == null || player == null) {
            throw new IllegalArgumentException("GameState, bank, and player cannot be null.");
        }

        int[] counts = new int[RESOURCE_TYPES.length];
        int total = 0;
        for (int i = 0; i < RESOURCE_TYPES.length; i++) {
            counts[i] = player.getResourceCount(RESOURCE_TYPES[i]);
            total += counts[i];
        }

        int discardCount = total / 2;
        int[] discarded = new int[RESOURCE_TYPES.length];
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int remaining = discardCount; remaining > 0; remaining--) {
            int resourceIndex = random.nextInt(total--);
            for (int i = 0; i < counts.length; i++) {
                resourceIndex -= counts[i];
                if (resourceIndex < 0) {
                    counts[i]--;
                    discarded[i]++;
                    break;
                }
            }
        }

        BankService bankService = new BankService(state.getBank());
        for (int i = 0; i < RESOURCE_TYPES.length; i++) {
            if (discarded[i] > 0) {
                bankService.discardResource(player, RESOURCE_TYPES[i], discarded[i]);
            }
        }
    }

    public void moveRobber(GameState state, Tile destination){
        if (state == null || destination == null) {
            throw new IllegalArgumentException("GameState and destination tile cannot be null.");
        }

        state.getBoard().moveRobber(destination);
    }

    public List<Player> getStealablePlayers(GameState state) {
        if (state == null || state.getBoard().getRobberTile() == null) {
            return List.of();
        }

        Player currentPlayer = state.getCurrentPlayer();
        Set<Player> targets = new LinkedHashSet<>();
        for (Node node : state.getBoard().getRobberTile().getCornerNodes()) {
            if (!node.hasBuilding()) {
                continue;
            }

            Player owner = node.getBuilding().getOwner();
            if (owner != currentPlayer && owner.getAllResourceCount() > 0) {
                targets.add(owner);
            }
        }

        return new ArrayList<>(targets);
    }

    public void stealResource(GameState state, Player source, Player target){
        if (state == null || source == null || target == null) {
            throw new IllegalArgumentException("GameState, source, and target cannot be null.");
        }
        if (source == target || source.getAllResourceCount() <= 0) {
            return;
        }

        int total = source.getAllResourceCount();
        int resourceIndex = ThreadLocalRandom.current().nextInt(total);
        for (ResourceType type : RESOURCE_TYPES) {
            resourceIndex -= source.getResourceCount(type);
            if (resourceIndex < 0) {
                source.removeResource(type, 1);
                target.addResource(type, 1);
                return;
            }
        }

    }
}
