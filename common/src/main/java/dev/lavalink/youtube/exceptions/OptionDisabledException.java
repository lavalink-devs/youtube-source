package dev.lavalink.youtube.exceptions;

public class OptionDisabledException extends RuntimeException {
    public OptionDisabledException(String message) {
        super(message, null, true, false);
    }
}
