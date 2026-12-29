package dev.lavalink.youtube.clients.skeleton;

import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface TrackBuilder {
    AudioTrack build(
        @NotNull YoutubeAudioSourceManager source,
        @NotNull JsonBrowser json,
        @NotNull String title,
        @NotNull String author,
        long duration,
        @NotNull String videoId,
        boolean isStream
    );
}
