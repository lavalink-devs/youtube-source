package dev.lavalink.youtube.clients;

import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpInterface;
import dev.lavalink.youtube.clients.ClientConfig.AndroidVersion;
import dev.lavalink.youtube.http.OauthClient;
import org.jetbrains.annotations.NotNull;

public class AndroidVr extends Android {
    public static String CLIENT_VERSION = "1.64.34";
    public static AndroidVersion ANDROID_VERSION = AndroidVersion.ANDROID_10;

    public static ClientConfig BASE_CONFIG = new ClientConfig()
        .withUserAgent(String.format("com.google.android.apps.youtube.vr.pico/%s (Linux; U; Android %s; en_US; A8110 Build/5.13.7) gzip", CLIENT_VERSION, ANDROID_VERSION.getOsVersion()))
        .withClientName("ANDROID_VR")
        .withClientField("clientVersion", CLIENT_VERSION)
        .withClientField("androidSdkVersion", ANDROID_VERSION.getSdkVersion())
        .withClientField("deviceMake", "Pico")
        .withClientField("deviceModel", "A8110")
        .withClientField("osName", "Android")
        .withClientField("osVersion", ANDROID_VERSION.getOsVersion());

    protected ClientOptions options;

    public AndroidVr() {
        this(ClientOptions.DEFAULT);
    }

    public AndroidVr(@NotNull ClientOptions options) {
        super(options, false);
    }

    @Override
    @NotNull
    protected ClientConfig getBaseClientConfig(@NotNull HttpInterface httpInterface) {
        return BASE_CONFIG.copy();
    }


    @Override
    public boolean supportsOAuth() {
        return true;
    }

    @Override
    public OauthClient getOauthClient() {
        return OauthClient.VR;
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return BASE_CONFIG.getName();
    }

    @Override
    @NotNull
    protected String extractPlaylistName(@NotNull JsonBrowser json) {
        return json.get("header").get("playlistHeaderRenderer").get("title").get("runs").index(0).get("text").text();
    }
}
