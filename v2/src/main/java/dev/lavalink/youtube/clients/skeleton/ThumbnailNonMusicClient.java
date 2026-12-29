package dev.lavalink.youtube.clients.skeleton;

import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;
import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import com.sedmelluq.discord.lavaplayer.tools.ThumbnailTools;
import com.sedmelluq.discord.lavaplayer.tools.Units;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpInterface;
import com.sedmelluq.discord.lavaplayer.track.AudioItem;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo;
import dev.lavalink.youtube.exceptions.CannotBeLoaded;
import dev.lavalink.youtube.exceptions.OptionDisabledException;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.track.TemporalInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * The base class for a client that is used for everything except music.youtube.com.
 * This class is deprecated.
 * Extend the non-thumbnail counterpart and override the {@link Client#buildAudioTrack(YoutubeAudioSourceManager, JsonBrowser, String, String, long, String, boolean)}
 * method instead.
 */
public abstract class ThumbnailNonMusicClient extends NonMusicClient {
    private static final Logger log = LoggerFactory.getLogger(ThumbnailNonMusicClient.class);

    /**
     * Builds an audio track with the given parameters.
     * Hint: You can use {@link YoutubeAudioSourceManager#buildAudioTrack(AudioTrackInfo)} to
     * build a track with the given AudioTrackInfo.
     * @param source The source responsible for this track.
     * @param json The video JSON. This can be used to extract extra metadata.
     * @param title The title of the video.
     * @param author The video uploader.
     * @param duration The duration of the video.
     * @param videoId The video identifier.
     * @param isStream Whether this video is a livestream.
     * @return The built audio track.
     */
    @NotNull
    @Override
    // check this is being called
    public AudioTrack buildAudioTrack(@NotNull YoutubeAudioSourceManager source,
                                      @NotNull JsonBrowser json,
                                      @NotNull String title,
                                      @NotNull String author,
                                      long duration,
                                      @NotNull String videoId,
                                      boolean isStream) {
        String thumbnailUrl = ThumbnailTools.getYouTubeThumbnail(json, videoId);
        AudioTrackInfo info = new AudioTrackInfo(
            title, author, duration, videoId, isStream, WATCH_URL + videoId, thumbnailUrl, null
        );

        return source.buildAudioTrack(info);
    }
}
