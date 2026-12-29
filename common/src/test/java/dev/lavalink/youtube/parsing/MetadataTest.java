package dev.lavalink.youtube.parsing;

import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import dev.lavalink.youtube.utils.JsonTools;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MetadataTest {

    @Test
    void durationFromLengthTextSimpleText() throws IOException {
        // Shape returned for WEB search results (videoRenderer).
        JsonBrowser json = JsonBrowser.parse(
                "{\"videoId\":\"is8UDe2PhKQ\",\"lengthText\":{\"simpleText\":\"3:24\"}}");
        assertEquals("3:24", JsonTools.findNonNullText(json, Metadata.audioTrackDuration));
    }

    @Test
    void durationFromLengthTextRuns() throws IOException {
        JsonBrowser json = JsonBrowser.parse(
                "{\"lengthText\":{\"runs\":[{\"text\":\"1:02:03\"}]}}");
        assertEquals("1:02:03", JsonTools.findNonNullText(json, Metadata.audioTrackDuration));
    }

    @Test
    void durationMissingWhenLengthTextAbsent() throws IOException {
        JsonBrowser json = JsonBrowser.parse("{\"videoId\":\"is8UDe2PhKQ\"}");
        assertNull(JsonTools.findNonNullText(json, Metadata.audioTrackDuration));
    }
}
