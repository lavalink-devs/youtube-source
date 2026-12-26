package dev.lavalink.youtube.parsing;

import dev.lavalink.youtube.utils.JsonTools.Path;

public class Metadata {
    public static Path[] playlistName = new Path[] {
        new Path("header", "playlistHeaderRenderer", "title", "runs", 0, "text"),
        new Path("header", "pageHeaderRenderer", "pageTitle"),
        new Path("metadata", "playlistMetadataRenderer", "title")
    };

    public static Path[] lockupViewModelVideoId = new Path[] {
        new Path("contentId"),
        new Path("rendererContext", "commandContext", "onTap", "innertubeCommand", "watchEndpoint", "videoId")
    };

    public static Path[] audioTrackTitle = new Path[] {
        new Path("headline", "runs", 0, "text"),
        new Path("headline", "simpleText"),
        new Path("title", "runs", 0, "text"),
        new Path("title", "simpleText")
    };

    public static Path[] audioTrackAuthor = new Path[] {
        new Path("longBylineText", "runs", 0, "text"),
        new Path("shortBylineText", "runs", 0, "text")
    };

    public static Path[] audioTrackDuration = new Path[] {
        new Path("lengthText", "runs", 0, "text"),
        new Path("simpleText")
    };
}
