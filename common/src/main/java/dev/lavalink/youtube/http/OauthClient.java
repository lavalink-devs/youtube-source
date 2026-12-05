package dev.lavalink.youtube.http;

import org.jetbrains.annotations.NotNull;

public enum OauthClient {
    TV(/* clientId */ "861556708454-d6dlm3lh05idd8npek18k6be8ba3oc68.apps.googleusercontent.com",
        /* clientSecret */ "SboVhoG9s0rNafixCSGGKXAT",
        /* scopes */ "http://gdata.youtube.com https://www.googleapis.com/auth/youtube",
        /* deviceModel */ "ytlr::"),

    VR(/* clientId */ "652469312169-4lvs9bnhr9lpns9v451j5oivd81vjvu1.apps.googleusercontent.com",
        /* clientSecret */ "3fTWrBJI5Uojm1TK7_iJCW5Z",
        /* scopes */ "https://www.googleapis.com/auth/youtube",
        /* deviceModel */ "PICO4");

    private final String clientId;
    private final String clientSecret;
    private final String scopes;
    private final String deviceModel;

    OauthClient(@NotNull String clientId, @NotNull String clientSecret, @NotNull String scopes, @NotNull String deviceModel) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.scopes = scopes;
        this.deviceModel = deviceModel;
    }

    public String getClientId() {
        return this.clientId;
    }

    public String getClientSecret() {
        return this.clientSecret;
    }

    public String getScopes() {
        return this.scopes;
    }

    public String getDeviceModel() {
        return this.deviceModel;
    }
}
