package dev.lavalink.youtube.oauth;

import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.TimeUnit;

public class OauthToken {
    /**
     * The client type this token belongs to.
     */
    private final OauthClient clientType;

    /**
     * The refresh token, used to generate access tokens.
     */
    private final String refreshToken;

    /**
     * The identifying type used in Authorization headers (e.g., "Bearer")
     */
    private String tokenType;

    /**
     * The access token, used in API requests.
     */
    private String accessToken;

    /**
     * The Epoch timestamp denoting when this token expires, in milliseconds.
     */
    private long expiresMsTimestamp;

    /**
     * The number of times this token has failed to refresh consecutively.
     * When a token successfully yields a new access token, this counter is reset.
     */
    private int consecutiveRefreshFails;

    /**
     * Construct a new Oauth Token.
     * @param clientType The type of client the refresh token belongs to.
     *                   Tokens that are assigned to a client different to the one they were generated
     *                   with may cause errors as they are considered incompatible across OAuth clients.
     * @param refreshToken The token to be used for generating access tokens.
     */
    public OauthToken(@NotNull final OauthClient clientType, @NotNull final String refreshToken) {
        //noinspection ConstantValue
        if (clientType == null) {
            throw new IllegalArgumentException("clientType may not be null!");
        }

        if (DataFormatTools.isNullOrEmpty(refreshToken)) {
            throw new IllegalArgumentException("refreshToken may not be null or empty!");
        }

        this.clientType = clientType;
        this.refreshToken = refreshToken;
        this.consecutiveRefreshFails = 0;
    }

    @NotNull
    public OauthClient getClientType() {
        return clientType;
    }

    @NotNull
    public String getRefreshToken() {
        return refreshToken;
    }

    /**
     * Returns the type of access token that has been generated.
     * @return The token type, or {@code null} if a token hasn't been successfully generated yet.
     */
    @Nullable
    public String getTokenType() {
        return tokenType;
    }

    /**
     * @return The generated access token, or {@code null} if one hasn't been successfully generated yet.
     */
    @Nullable
    public String getAccessToken() {
        return accessToken;
    }

    public long getExpiresMsTimestamp() {
        return expiresMsTimestamp;
    }

    /**
     * @return The consecutive number of times this refresh token has failed to yield a new access token.
     */
    public int getConsecutiveRefreshFails() {
        return consecutiveRefreshFails;
    }

    public boolean shouldRefresh() {
        // token refresh buffer is built into the timestamp when generating an access token
        return System.currentTimeMillis() >= expiresMsTimestamp;
    }

    public boolean isValid() {
        return !DataFormatTools.isNullOrEmpty(accessToken) && !DataFormatTools.isNullOrEmpty(tokenType) && !shouldRefresh();
    }

    void setAccessToken(String accessToken, String tokenType, long expiresMsTimestamp) {
        this.consecutiveRefreshFails = 0;
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresMsTimestamp = expiresMsTimestamp;
    }

    void deferTokenRefresh() {
        this.expiresMsTimestamp = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);
    }

    /**
     * @return The new consecutive refresh fail count.
     */
    int markRefreshFailed() {
        return ++this.consecutiveRefreshFails;
    }
}
