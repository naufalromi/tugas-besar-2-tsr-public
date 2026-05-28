package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;

public class VictoryPointCard implements ExperimentCard {
    @Override
    public String getCardName() {
        return "Kartu Poin Kemenangan (VP)";
    }

    @Override
    public String getDescription() {
        return "Memberikan 1 Poin Kemenangan (VP).";
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        if (player == null) throw new IllegalArgumentException("Pemain tidak boleh null!");

        int currentVp = player.getVictoryPoint();
        player.addVictoryPoint(1);

        assert player.getVictoryPoint() == currentVp + 1 : "Fatal Error: Gagal menambahkan VP dari kartu!";

        System.out.println(player.getName() + " mendapatkan +1 VP!");

        // TODO: (Di Service) Pindahkan kartu ini ke Deck Buangan (Discard Pile) karena efeknya sudah selesai dieksekusi.
    }
}