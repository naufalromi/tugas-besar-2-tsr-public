package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.TurnPhase;

public class KnightCard implements ExperimentCard {
    private static final int MIN_LARGEST_ARMY_SIZE = 3;

    @Override
    public String getCardName() {
        return "Kartu Penjaga (Knight)";
    }

    @Override
    public String getDescription() {
        return "Pindahkan Nimon Ungu ke petak baru dan curi 1 kartu acak dari pemain di sekitar petak tersebut.";
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        if (state == null || player == null) {
            throw new IllegalArgumentException("GameState dan Player tidak boleh null!");
        }

        System.out.println(player.getName() + " memainkan Kartu Penjaga (Knight)!");

        state.setTurnPhase(TurnPhase.MOVING_ROBBER);
        player.addPlayedKnight();
        updateLargestArmyHolder(state);
        // TODO: 1. (Di Service) Ubah turnPhase di GameState menjadi MOVING_ROBBER.
        // TODO: 2. (Di UI) Munculkan layar agar pemain bisa memilih Heksagon (Tile) baru untuk Nimon.
        // TODO: 3. (Di Service) Panggil Board.moveRobber(Tile destinasi). Pastikan bukan petak yang sama.
        // TODO: 4. (Di UI & Service) Jika ada bangunan pemain lain di sudut Tile tersebut, minta pemain memilih 1 korban.
        // TODO: 5. (Di Service) Curi 1 resource acak dari inventory korban dan masukkan ke inventory 'player'.
        // TODO: 6. (Di Service) Simpan/tandai kartu ini sebagai "Kartu Terbuka" di profil 'player' untuk mengecek syarat Largest Army (Pasukan Terbesar).
    }

    private void updateLargestArmyHolder(GameState state) {
        Player currentHolder = state.getLargestArmyHolder();
        Player bestPlayer = null;
        int bestScore = 0;
        int currentHolderScore = 0;
        boolean bestScoreTied = false;

        for (Player candidate : state.getAllPlayers()) {
            int score = candidate.getPlayedKnightCount();
            if (candidate.equals(currentHolder)) {
                currentHolderScore = score;
            }
            if (score > bestScore) {
                bestPlayer = candidate;
                bestScore = score;
                bestScoreTied = false;
            } else if (score == bestScore && score > 0) {
                bestScoreTied = true;
            }
        }

        if (currentHolder != null && currentHolderScore >= MIN_LARGEST_ARMY_SIZE && currentHolderScore == bestScore) {
            state.setLargestArmyHolder(currentHolder);
        } else if (bestScore >= MIN_LARGEST_ARMY_SIZE && !bestScoreTied) {
            state.setLargestArmyHolder(bestPlayer);
        } else {
            state.setLargestArmyHolder(null);
        }
    }
}
