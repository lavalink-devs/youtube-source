package dev.lavalink.youtube.plugin;

import dev.lavalink.youtube.oauth.OauthClient;

import java.util.List;

public class YoutubeOauthConfig {
    private OauthClient initialize;
    private int maxConsecutiveRefreshFailCount;
    private boolean randomRotation;
    private List<String> tv;
    private List<String> vr;

    public OauthClient getInitialize() {
        return initialize;
    }

    public int getMaxConsecutiveRefreshFailCount() {
        return maxConsecutiveRefreshFailCount;
    }

    public boolean getRandomRotation() {
        return randomRotation;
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

    public void setMaxConsecutiveRefreshFailCount(int maxConsecutiveRefreshFailCount) {
        this.maxConsecutiveRefreshFailCount = maxConsecutiveRefreshFailCount;
    }

    public void setRandomRotation(boolean randomRotation) {
        this.randomRotation = randomRotation;
    }

    public void setTv(List<String> tv) {
        this.tv = tv;
    }

    public void setVr(List<String> vr) {
        this.vr = vr;
    }
}
