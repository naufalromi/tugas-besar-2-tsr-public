package catan.exceptions;

public class NoMoreAssetException extends RuntimeException {
    public NoMoreAssetException(String message) {
        super(message);
    }
}
