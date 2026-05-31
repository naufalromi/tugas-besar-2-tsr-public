package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.TurnPhase;

public class RoadBuildingCard implements ExperimentCard {

    @Override
    public String getCardName() {
        return "Konstruksi Cepat (Road Building)";
    }

    @Override
    public String getDescription() {
        return "Tempatkan 2 Pipa Transportasi baru secara gratis sesuai aturan pembangunan.";
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        if (state == null || player == null) {
            throw new IllegalArgumentException("GameState dan Player tidak boleh null!");
        }

        state.setTurnPhase(TurnPhase.ROAD_BUILDING);
        //System.out.println(player.getName() + " memainkan Konstruksi Cepat! Mendapat 2 Pipa gratis.");

        // TODO: 1. (Di Service) Berikan tanda/token khusus di profil 'player' bahwa dia memiliki sisa 2 pembangunan pipa gratis pada giliran ini.
        // TODO: 2. (Di UI) Buka mode pembangunan pipa di papan permainan tanpa meminta resource dari dompet pemain.
        // TODO: 3. (Di Service) Setiap kali pemain klik Edge, validasi penempatan pipa (harus menyambung dengan aset miliknya).
        // TODO: 4. (Di Service) Setelah kedua pipa selesai diletakkan, buang kartu ini ke Deck Buangan (Discard Pile).
    }
}