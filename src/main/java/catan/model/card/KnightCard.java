package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.TurnPhase;

public class KnightCard implements ExperimentCard {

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
        // TODO: 1. (Di Service) Ubah turnPhase di GameState menjadi MOVING_ROBBER.
        // TODO: 2. (Di UI) Munculkan layar agar pemain bisa memilih Heksagon (Tile) baru untuk Nimon.
        // TODO: 3. (Di Service) Panggil Board.moveRobber(Tile destinasi). Pastikan bukan petak yang sama.
        // TODO: 4. (Di UI & Service) Jika ada bangunan pemain lain di sudut Tile tersebut, minta pemain memilih 1 korban.
        // TODO: 5. (Di Service) Curi 1 resource acak dari inventory korban dan masukkan ke inventory 'player'.
        // TODO: 6. (Di Service) Simpan/tandai kartu ini sebagai "Kartu Terbuka" di profil 'player' untuk mengecek syarat Largest Army (Pasukan Terbesar).
    }
}