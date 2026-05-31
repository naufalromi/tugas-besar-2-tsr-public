package catan.exceptions;

public class MoneyNotInsufficient extends RuntimeException {
    public MoneyNotInsufficient(String message) {
        super(message);
    }
}