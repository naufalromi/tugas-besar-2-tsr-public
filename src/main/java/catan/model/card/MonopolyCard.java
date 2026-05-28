package catan.model.card;

import catan.api.ExperimentCard;
import catan.api.GameState;
import catan.api.Player;
import catan.model.value.ResourceType;

public class MonopolyCard implements ExperimentCard {
    private ResourceType selectedResourceType;

    public ResourceType getSelectedResourceType() {
        return selectedResourceType;
    }

    /**
     * Method ini wajib dipanggil oleh UI/Controller setelah pemain menekan tombol pilihan resource,
     * sebelum Controller memanggil applyEffect().
     */
    public void selectResourceType(ResourceType resourceType) {
        if (resourceType == null) {
            throw new IllegalArgumentException("Tipe resource tidak boleh null!");
        }
        this.selectedResourceType = resourceType;
    }

    @Override
    public String getCardName() {
        return "Monopoli Nimon (Monopoly)";
    }

    @Override
    public String getDescription() {
        return "Pilih 1 jenis sumber daya. Semua pemain lain HARUS menyerahkan SEMUA kartu sumber daya jenis tersebut kepadamu.";
    }

    @Override
    public void applyEffect(GameState state, Player player) {
        if (state == null || player == null) {
            throw new IllegalArgumentException("GameState dan Player tidak boleh null!");
        }

        if (selectedResourceType == null) {
            // TODO: (Di UI) Jika error ini muncul, belum ada pop-up dialog pemilihan resource.
            throw new IllegalStateException("Harus memilih jenis sumber daya terlebih dahulu sebelum Monopoli berjalan!");
        }

        System.out.println(player.getName() + " menggunakan Monopoli! Target: " + selectedResourceType);

        int totalStolen = state.getAllPlayers().stream()
                .filter(p -> !p.equals(player))
                .mapToInt(p -> {
                    int amount = p.getResourceCount(selectedResourceType);
                    if (amount > 0) {
                        p.removeResource(selectedResourceType, amount);
                    }
                    return amount;
                })
                .sum();

        if (totalStolen > 0) {
            player.addResource(selectedResourceType, totalStolen);
        }

        assert player.getResourceCount(selectedResourceType) >= totalStolen
                : "Fatal Error: Resource hasil monopoli hilang di tengah proses transfer!";

        System.out.println("Eksekusi berhasil! Total " + totalStolen + " " + selectedResourceType + " telah diklaim.");

        // TODO: (Di Service) Pindahkan kartu ini ke Deck Buangan (Discard Pile) karena efeknya sudah selesai dieksekusi.
    }
}