package catan.service;

import catan.api.GameState;
import catan.api.Player;
import catan.model.graph.TileComponent;
import catan.model.value.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RobberService {
    private static final ResourceType[] RESOURCE_TYPES = ResourceType.values();

    public List<Player> getPlayersRequiredToDiscard(GameState state){
        List<Player> robbed=new ArrayList<>();
        for (Player player: state.getAllPlayers()) {
            if (player.getAllResourceCount()>=7) {
                robbed.add(player);
            }
        }
        return robbed;
    }
    public void discardForSeven(GameState state, Player player){
        int[] counts = new int[RESOURCE_TYPES.length];
        int total = 0;
        for (int i = 0; i < RESOURCE_TYPES.length; i++) {
            counts[i] = player.getResourceCount(RESOURCE_TYPES[i]);
            total += counts[i];
        }

        int[] discarded = new int[RESOURCE_TYPES.length];
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int remaining = 7; remaining > 0; remaining--) {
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

        for (int i = 0; i < RESOURCE_TYPES.length; i++) {
            if (discarded[i] > 0) {
                player.removeResource(RESOURCE_TYPES[i], discarded[i]);
            }
        }
    }
    public void moveRobber(GameState state, TileComponent destination){

    }
    public void stealResource(GameState state, Player source, Player target){

    }
}
