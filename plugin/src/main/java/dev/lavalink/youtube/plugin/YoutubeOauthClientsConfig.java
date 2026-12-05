package dev.lavalink.youtube.plugin;

public class YoutubeOauthClientsConfig {
    private String refreshToken;
    private boolean skipInitialization = false;

    public String getRefreshToken() {
        return refreshToken;
    }

    public boolean getSkipInitialization() {
        return skipInitialization;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public void setSkipInitialization(boolean skipInitialization) {
        this.skipInitialization = skipInitialization;
    }
}
