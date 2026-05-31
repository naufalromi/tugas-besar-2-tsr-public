package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.TurnPhase;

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
        //ini anu, harusnya hanya boleh dipakai pas declare win. read spec
        if (player == null) throw new IllegalArgumentException("Pemain tidak boleh null!");

        int currentVp = player.getVictoryPoint();
        player.addVictoryPoint();

        assert player.getVictoryPoint() == currentVp + 1 : "Fatal Error: Gagal menambahkan VP dari kartu!";

        //System.out.println(player.getName() + " mendapatkan +1 VP!");
        state.setTurnPhase(TurnPhase.MAIN_PHASE); // Kartu VP tidak memiliki efek lanjutan, jadi langsung kembali ke fase MAIN_PHASE.
        // TODO: (Di Service) Pindahkan kartu ini ke Deck Buangan (Discard Pile) karena efeknya sudah selesai dieksekusi.
    }
}