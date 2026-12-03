package dev.lavalink.youtube.plugin;

import static com.sedmelluq.discord.lavaplayer.tools.Units.CONTENT_LENGTH_UNKNOWN;

final class StreamContentLength {
    private StreamContentLength() {
    }

    static boolean isKnown(long length) {
        return length >= 0 && length != CONTENT_LENGTH_UNKNOWN;
    }
}
