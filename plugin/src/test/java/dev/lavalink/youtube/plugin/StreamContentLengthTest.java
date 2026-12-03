package dev.lavalink.youtube.plugin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreamContentLengthTest {
    @Test
    void onlyKnownNonNegativeLengthsAreSent() {
        assertFalse(StreamContentLength.isKnown(Long.MAX_VALUE));
        assertFalse(StreamContentLength.isKnown(-1));
        assertTrue(StreamContentLength.isKnown(0));
        assertTrue(StreamContentLength.isKnown(4031994));
    }
}
