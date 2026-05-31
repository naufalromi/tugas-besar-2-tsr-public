package catan.plugin_example.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.ResourceType; 

public class HengkerCard implements ExperimentCard {

    @Override
    public String getCardName() {
        return "HengkerCard";
    }

    @Override
    public String getDescription() {
        return "Mengeksploitasi kerentanan mikroarsitektur pada Bank Catan. Dapatkan 2 KAYU dan 2 BATA secara instan.";
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        if (state == null || player == null) {
            throw new IllegalArgumentException("GameState dan Player tidak boleh null!");
        }

        System.out.println("[PLUGIN EXECUTION] " + player.getName() + " mengeksekusi kerentanan bank!");
        player.addResource(ResourceType.KAYU, 2);
        player.addResource(ResourceType.BATUBATA, 2);

        System.out.println(">>> HengkerCard berhasil dijalankan! Sistem plugin beroperasi dengan lancar.");
    }
}