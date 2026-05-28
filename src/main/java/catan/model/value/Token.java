package catan.model.value;

public class Token {
    private final int value;

    public Token(int value) {
        if (value < 2 || value > 12 || value == 7) {
            throw new IllegalArgumentException("Nilai Token tidak sah! Harus berupa rentang 2-12 tanpa angka 7.");
        }
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public boolean isHighProbability() {
        // Belum diimplementasikan.
        return value == 6 || value == 8;
    }
}
