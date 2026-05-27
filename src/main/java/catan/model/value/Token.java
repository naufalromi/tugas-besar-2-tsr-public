package catan.model.value;

public class Token {
    private final int value;

    public Token(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public boolean isHighProbability() {
        // Belum diimplementasikan.
        return false;
    }
}
