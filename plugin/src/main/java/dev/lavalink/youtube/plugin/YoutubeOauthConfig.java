package dev.lavalink.youtube.plugin;

import dev.lavalink.youtube.oauth.OauthClient;

import java.util.List;

public class YoutubeOauthConfig {
    private OauthClient initialize;
    private List<String> tv;
    private List<String> vr;

    public OauthClient getInitialize() {
        return initialize;
    }

    public List<String> getTv() {
        return tv;
    }

    public List<String> getVr() {
        return vr;
    }

    public void setInitialize(OauthClient initialize) {
        this.initialize = initialize;
    }

    public void setTv(List<String> tv) {
        this.tv = tv;
    }

    public void setVr(List<String> vr) {
        this.vr = vr;
    }
}
