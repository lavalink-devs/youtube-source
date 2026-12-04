import dev.lavalink.youtube.track.format.StreamFormat;
import dev.lavalink.youtube.track.format.TrackFormats;
import org.apache.http.entity.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

public class TrackFormatsTest {
    private static StreamFormat opus(int itag, long bitrate, boolean isDefault, boolean isOriginal) {
        return new StreamFormat(ContentType.parse("audio/webm; codecs=\"opus\""), itag, bitrate, 1000000, 2,
            "https://example.com/" + itag, null, null, "sig", isDefault, isOriginal, false);
    }

    @Test
    public void prefersOriginalOverDefaultDub() {
        // As YouTube returns an auto-dubbed video with no language sent: the English dub is
        // flagged default and even has the higher bitrate; the Spanish original is not.
        StreamFormat dub = opus(251, 130000, true, false);
        StreamFormat original = opus(251, 106000, false, true);

        StreamFormat best = new TrackFormats(Arrays.asList(dub, original), "").getBestFormat();
        Assertions.assertSame(original, best);
    }

    @Test
    public void fallsBackToDefaultWhenNoTrackIsMarkedOriginal() {
        StreamFormat low = opus(250, 70000, true, false);
        StreamFormat high = opus(251, 130000, true, false);
        StreamFormat nonDefault = opus(251, 160000, false, false);

        StreamFormat best = new TrackFormats(Arrays.asList(low, high, nonDefault), "").getBestFormat();
        Assertions.assertSame(high, best);
    }
}
