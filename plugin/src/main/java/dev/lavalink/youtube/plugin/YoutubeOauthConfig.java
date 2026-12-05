package dev.lavalink.youtube.plugin;

public class YoutubeOauthConfig {
    private boolean enabled = false;
    private YoutubeOauthClientsConfig tv;
    private YoutubeOauthClientsConfig vr;

    public boolean getEnabled() {
        return enabled;
    }

    public YoutubeOauthClientsConfig getTv() {
        return tv;
    }

    public YoutubeOauthClientsConfig getVr() {
        return vr;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setTv(YoutubeOauthClientsConfig tv) {
        this.tv = tv;
    }

    public void setVr(YoutubeOauthClientsConfig vr) {
        this.vr = vr;
    }
}
