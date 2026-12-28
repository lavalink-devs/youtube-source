package dev.lavalink.youtube.track.format;

import org.apache.http.entity.ContentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Describes an available media format for a track
 */
public class StreamFormat {
  private final FormatInfo info;
  private final ContentType type;
  private final int itag;
  private final long bitrate;
  private final long contentLength;
  private final long audioChannels;
  private final String url;
  private final String nParameter;
  private final String signature;
  private final String signatureKey;
  private final boolean defaultAudioTrack;
  private final boolean originalAudioTrack;
  private final boolean isDrc;
  private final long lastModified;
  private final String xtags;

  /**
   * Same as the full constructor, for a format not known to carry the original audio track.
   */
  public StreamFormat(
      ContentType type,
      int itag,
      long bitrate,
      long contentLength,
      long audioChannels,
      String url,
      String nParameter,
      String signature,
      String signatureKey,
      boolean isDefaultAudioTrack,
      boolean isDrc
  ) {
    this(type, itag, bitrate, contentLength, audioChannels, url, nParameter, signature, signatureKey, isDefaultAudioTrack, false, isDrc, 0, null);
  }

  /**
   * @param type Mime type of the format
   * @param bitrate Bitrate of the format
   * @param contentLength Length in bytes of the media
   * @param audioChannels Number of audio channels
   * @param url Base URL for the playback of this format. May be {@code null} for SABR-only formats.
   * @param nParameter n parameter for this format
   * @param signature Cipher signature for this format
   * @param signatureKey The key to use for deciphered signature in the final playback URL
   * @param isDefaultAudioTrack Whether this format contains an audio track that is used by default.
   * @param isOriginalAudioTrack Whether this format contains the video's original audio track, as
   *                             opposed to a dubbed one.
   * @param isDrc Whether this format has Dynamic Range Compression.
   * @param lastModified The format's last-modified timestamp (lmt), used for SABR requests.
   * @param xtags The format's xtags string, used for SABR requests.
   * @param isDrc Whether this format has Dynamic Range Compression.
   */
  public StreamFormat(
      ContentType type,
      int itag,
      long bitrate,
      long contentLength,
      long audioChannels,
      String url,
      String nParameter,
      String signature,
      String signatureKey,
      boolean isDefaultAudioTrack,
      boolean isOriginalAudioTrack,
      boolean isDrc,
      long lastModified,
      String xtags
  ) {
    this.info = FormatInfo.get(type);
    this.type = type;
    this.itag = itag;
    this.bitrate = bitrate;
    this.contentLength = contentLength;
    this.audioChannels = audioChannels;
    this.url = url;
    this.nParameter = nParameter;
    this.signature = signature;
    this.signatureKey = signatureKey;
    this.defaultAudioTrack = isDefaultAudioTrack;
    this.originalAudioTrack = isOriginalAudioTrack;
    this.isDrc = isDrc;
    this.lastModified = lastModified;
    this.xtags = xtags;
  }

  /**
   * @return Format container and codec info
   */
  @Nullable
  public FormatInfo getInfo() {
    return info;
  }

  /**
   * @return Mime type of the format
   */
  @NotNull
  public ContentType getType() {
    return type;
  }

  public int getItag() {
    return itag;
  }

  /**
   * @return Bitrate of the format
   */
  public long getBitrate() {
    return bitrate;
  }

  /**
   * @return Count of audio channels in format
   */
  public long getAudioChannels() {
    return audioChannels;
  }

  /**
   * @return Base URL for the playback of this format
   */
  @NotNull
  public URI getUrl() {
    try {
      return new URI(url);
    } catch (URISyntaxException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * @return {@code true} if this format has no direct playback URL and must be played via SABR.
   */
  public boolean isSabr() {
    return url == null;
  }

  /**
   * @return The format's last-modified timestamp (lmt), used to identify the format in SABR requests.
   */
  public long getLastModified() {
    return lastModified;
  }

  /**
   * @return The format's xtags string, used to identify the format in SABR requests.
   */
  @Nullable
  public String getXtags() {
    return xtags;
  }

  /**
   * @return Length in bytes of the media
   */
  public long getContentLength() {
    return contentLength;
  }

  /**
   * @return n parameter for this format
   */
  @Nullable
  public String getNParameter() {
    return nParameter;
  }

  /**
   * @return Cipher signature for this format
   */
  @Nullable
  public String getSignature() {
    return signature;
  }

  /**
   * @return The key to use for deciphered signature in the final playback URL
   */
  @Nullable
  public String getSignatureKey() {
    return signatureKey;
  }

  /**
   * @return Whether this format contains an audio track that is used by default.
   */
  public boolean isDefaultAudioTrack() {
    return defaultAudioTrack;
  }

  /**
   * @return Whether this format contains the video's original audio track, as opposed to a dubbed one.
   */
  public boolean isOriginalAudioTrack() {
    return originalAudioTrack;
  }

  /**
   * @return Whether this format has Dynamic Range Compression.
   */
  public boolean isDrc() {
    return isDrc;
  }

  @Override
  public String toString() {
    return "YoutubeStreamFormat{" +
        "itag=" + itag +
        ", type=" + type +
        ", bitrate=" + bitrate +
        ", audioChannels=" + audioChannels +
        ", isDrc=" + isDrc +
        ", isSabr=" + (url == null) +
        ", nParam=" + nParameter +
        ", sigKey=" + signatureKey +
        ", sig=" + signature +
        '}';
  }
}
