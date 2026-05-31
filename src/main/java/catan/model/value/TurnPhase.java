package catan.model.value;

public enum TurnPhase {
    INITIAL_SETUP,      // Fase awal menaruh 2 Settlement & 2 Road
    WAITING_FOR_DICE,   // Menunggu pemain melempar dadu
    DISCARDING_CARDS,   // Angka 7 keluar, pemain yang kartunya > 7 wajib buang
    MOVING_ROBBER,      // Menunggu pemain memindahkan Nimons dan memilih korban
    MAIN_PHASE,         // Fase utama: bisa Build, Trade, Play Dev Card
    GAME_OVER,          // Permainan selesai
    ROAD_BUILDING       // Fase khusus setelah main phase jika pemain memainkan kartu Road Building
}