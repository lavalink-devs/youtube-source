package dev.lavalink.youtube.oauth;

import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;
import org.jetbrains.annotations.NotNull;

public class InjectedToken {
    private final OauthClient clientType;
    private final String accessToken;

    public InjectedToken(@NotNull OauthClient clientType, @NotNull String accessToken) {
        //noinspection ConstantValue
        if (clientType == null) {
            throw new IllegalArgumentException("clientType may not be null!");
        }

        if (DataFormatTools.isNullOrEmpty(accessToken)) {
            throw new IllegalArgumentException("accessToken may not be null or empty!");
        }

        this.clientType = clientType;
        this.accessToken = accessToken;
    }

    @NotNull
    public OauthClient getClientType() {
        return clientType;
    }

    @NotNull
    public String getAccessToken() {
        return accessToken;
    }
}
