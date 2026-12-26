package dev.lavalink.youtube.exceptions;

public class ExceptionWithResponseBody extends RuntimeException {
    private final String responseBody;

    public ExceptionWithResponseBody(String message, String responseBody) {
        super(message);
        this.responseBody = responseBody;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
