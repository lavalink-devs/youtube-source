package dev.lavalink.youtube.track.format;

import org.apache.http.entity.ContentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.sedmelluq.discord.lavaplayer.container.Formats.*;

/**
 * The mime type and codec info of a YouTube track format.
 */
public enum FormatInfo {
    WEBM_OPUS(MIME_AUDIO_WEBM, CODEC_OPUS, "webm"),
    WEBM_VORBIS(MIME_AUDIO_WEBM, CODEC_VORBIS, "webm"),
    MP4_AAC_LC(MIME_AUDIO_MP4, CODEC_AAC_LC, "mp4"),
    WEBM_VIDEO_VORBIS(MIME_VIDEO_WEBM, CODEC_VORBIS, "webm"),
    MP4_VIDEO_AAC_LC(MIME_VIDEO_MP4, CODEC_AAC_LC, "mp4");

    /**
     * Mime type of the format
     */
    public final String mimeType;
    /**
     * Codec name of the format
     */
    public final String codec;

    /**
     * File extension of the format
     */
    public final String extension;

    FormatInfo(String mimeType, String codec, String extension) {
        this.mimeType = mimeType;
        this.codec = codec;
        this.extension = extension;
    }

    /**
     * Find a matching format info instance from a content type.
     * @param contentType The content type to use for matching against known formats
     * @return The format info entry that matches the content type
     */
    @Nullable
    public static FormatInfo get(@NotNull ContentType contentType) {
        String mimeType = contentType.getMimeType();
        String codec = contentType.getParameter("codecs");

        // Check accurate matches
        for (FormatInfo formatInfo : FormatInfo.values()) {
            if (formatInfo.mimeType.equals(mimeType) && formatInfo.codec.equals(codec)) {
                return formatInfo;
            }
        }

        // Check for substring matches
        for (FormatInfo formatInfo : FormatInfo.values()) {
            if (formatInfo.mimeType.equals(mimeType) && codec.contains(formatInfo.codec)) {
                return formatInfo;
            }
        }

        return null;
    }
}
