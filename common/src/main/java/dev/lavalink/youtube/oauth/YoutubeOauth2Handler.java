package dev.lavalink.youtube.oauth;

import com.grack.nanojson.JsonWriter;
import com.sedmelluq.discord.lavaplayer.tools.DataFormatTools;
import com.sedmelluq.discord.lavaplayer.tools.ExceptionTools;
import com.sedmelluq.discord.lavaplayer.tools.JsonBrowser;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpClientTools;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpInterface;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpInterfaceManager;
import com.sun.org.apache.xpath.internal.axes.ChildTestIterator;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static dev.lavalink.youtube.oauth.OauthConstants.OAUTH_FETCH_CONTEXT_ATTRIBUTE;

public class YoutubeOauth2Handler {
    private static final Logger log = LoggerFactory.getLogger(YoutubeOauth2Handler.class);
    private static int fetchErrorLogCount = 0;

    private final HttpInterfaceManager httpInterfaceManager;
    private final HashMap<OauthClient, OauthToken> tokens;

    public YoutubeOauth2Handler(@NotNull HttpInterfaceManager httpInterfaceManager) {
        this.httpInterfaceManager = httpInterfaceManager;
        this.tokens = new HashMap<>();
    }

    public void initialize(@NotNull OauthClient client) {
        initializeAccessToken(client);
    }

    /**
     * Sets the refresh token for the given client. This replaces any existing token assigned to
     * the given {@link OauthClient}.
     * @param clientType The type of client to assign the refresh token to.
     *                   If the token did not originate from the given OAuth client, this may trigger
     *                   an exception when trying to generate an access token.
     * @param refreshToken The refresh token to use for generating access tokens.
     */
    public void setRefreshToken(@NotNull OauthClient clientType, @NotNull String refreshToken) {
        setRefreshToken(new OauthToken(clientType, refreshToken));
    }

    /**
     * Sets a refresh token for use with this source. If a token already exists for the
     * associated {@link OauthClient}, it will be replaced.
     * @param token The token to assign to this source.
     */
    public void setRefreshToken(@NotNull OauthToken token) {
        refreshAccessToken(token, true);
        // refresh here and assign if successful
        tokens.put(token.getClientType(), token);
    }

    /**
     * Removes the refresh token for the given client, if one is assigned.
     * @param client The client to remove the token for.
     */
    public void removeRefreshToken(@NotNull OauthClient client) {
        tokens.remove(client);
    }

    @Nullable
    public OauthToken getToken(@NotNull OauthClient client) {
        return tokens.get(client);
    }

    public boolean isOauthFetchContext(@NotNull HttpClientContext context) {
        return context.removeAttribute(OAUTH_FETCH_CONTEXT_ATTRIBUTE) == Boolean.TRUE;
    }

    /**
     * Makes a request to YouTube for a device code that users can then authorise to allow
     * this source to make requests using an account access token.
     * This will begin the oauth flow. If a refresh token is present, {@link #refreshAccessToken(OauthToken, boolean)} should
     * be used instead.
     */
    private void initializeAccessToken(@NotNull OauthClient client) {
        JsonBrowser response = fetchDeviceCode(client);

        log.debug("fetch device code response: {}", response.format());

        String verificationUrl = response.get("verification_url").text();
        String userCode = response.get("user_code").text();
        String deviceCode = response.get("device_code").text();
        long interval = response.get("interval").asLong(0) * 1000;

        log.info("==================================================");
        log.info("!!! DO NOT AUTHORISE WITH YOUR MAIN ACCOUNT, USE A BURNER !!!");
        log.info("OAUTH INTEGRATION ({}): To give youtube-source access to your account, go to {} and enter code {}", client, verificationUrl, userCode);
        log.info("!!! DO NOT AUTHORISE WITH YOUR MAIN ACCOUNT, USE A BURNER !!!");
        log.info("==================================================");

        Thread pollThread = new Thread(
            () -> pollForToken(client, deviceCode, interval == 0 ? 5000 : interval),
            "youtube-source-token-poller-" + client.name().toLowerCase(Locale.ROOT)
        );
        pollThread.setDaemon(true);
        pollThread.start();
    }

    /**
     * Retrieves a device code for use with the OAuth flow.
     * The returned payload will contain a user code and a device code, as well as a recommended poll interval,
     * which must be used to complete the flow.
     */
    @NotNull
    public JsonBrowser fetchDeviceCode(@NotNull OauthClient client) {
        // @formatter:off
        String requestJson = JsonWriter.string()
            .object()
                .value("client_id", client.getClientId())
                .value("scope", client.getScopes())
                .value("device_id", UUID.randomUUID().toString().replace("-", ""))
                .value("device_model", client.getDeviceModel())
            .end()
            .done();
        // @formatter:on

        HttpPost request = new HttpPost("https://www.youtube.com/o/oauth2/device/code");
        StringEntity body = new StringEntity(requestJson, ContentType.APPLICATION_JSON);
        request.setEntity(body);

        try (HttpInterface httpInterface = getHttpInterface();
             CloseableHttpResponse response = httpInterface.execute(request)) {
            HttpClientTools.assertSuccessWithContent(response, "device code fetch");
            return JsonBrowser.parse(response.getEntity().getContent());
        } catch (IOException e) {
            throw ExceptionTools.toRuntimeException(e);
        }
    }

    /**
     * Retrieve a refresh token from a given device code. This might not yield a successful response
     * if the OAuth flow for the given device code has not yet been completed, or the device code is invalid.
     * @param deviceCode The device code obtained from {@link #fetchDeviceCode(OauthClient)}
     */
    @NotNull
    public JsonBrowser fetchRefreshToken(@NotNull OauthClient client, @NotNull String deviceCode) throws IOException {
        try (HttpInterface httpInterface = getHttpInterface()) {
            return fetchRefreshToken(httpInterface, client, deviceCode);
        }
    }

    @NotNull
    private JsonBrowser fetchRefreshToken(@NotNull HttpInterface httpInterface, @NotNull OauthClient client, @NotNull String deviceCode) throws IOException {
        // @formatter:off
        String requestJson = JsonWriter.string()
            .object()
                .value("client_id", client.getClientId())
                .value("client_secret", client.getClientSecret())
                .value("code", deviceCode)
                .value("grant_type", "http://oauth.net/grant_type/device/1.0")
            .end()
            .done();
        // @formatter:on

        HttpPost request = new HttpPost("https://www.youtube.com/o/oauth2/token");
        StringEntity body = new StringEntity(requestJson, ContentType.APPLICATION_JSON);
        request.setEntity(body);

        try (CloseableHttpResponse response = httpInterface.execute(request)) {
            HttpClientTools.assertSuccessWithContent(response, "oauth2 token fetch");
            JsonBrowser parsed = JsonBrowser.parse(response.getEntity().getContent());
            log.debug("oauth2 token fetch response: {}", parsed.format());
            return parsed;
        } catch (IOException e) {
            throw ExceptionTools.toRuntimeException(e);
        }
    }

    private void pollForToken(@NotNull OauthClient client, @NotNull String deviceCode, long interval) {
        try (HttpInterface httpInterface = getHttpInterface()) {
            while (true) {
                try {
                    JsonBrowser response = fetchRefreshToken(httpInterface, client, deviceCode);

                    if (!response.get("error").isNull()) {
                        String error = response.get("error").text();

                        switch (error) {
                            case "authorization_pending":
                            case "slow_down":
                                Thread.sleep(interval);
                                continue;
                            case "expired_token":
                                log.error("OAUTH INTEGRATION ({}): The device token has expired. OAuth integration has been canceled.", client);
                                break;
                            case "access_denied":
                                log.error("OAUTH INTEGRATION ({}): Account linking was denied. OAuth integration has been canceled.", client);
                                break;
                            default:
                                log.error("Unhandled OAuth2 error: {}", error);
                                break;
                        }

                        return;
                    }

                    String refreshToken = response.get("refresh_token").text();
                    OauthToken token = new OauthToken(client, refreshToken);
                    updateTokens(token, response);
                    log.info("OAUTH INTEGRATION ({}): Token retrieved successfully. Store your refresh token as this can be reused. ({})", client, refreshToken);
                    return;
                } catch (InterruptedException | RuntimeException e) {
                    log.error("Failed to fetch OAuth2 token response", e);
                }
            }
        } catch (IOException e) {
            log.error("Failed to acquire HTTP interface for token polling", e);
        }
    }

    /**
     * Refreshes an access token using a supplied refresh token.
     *
     * @param force Whether to forcefully renew the access token, even if it doesn't necessarily
     *              need to be refreshed yet.
     */
    public void refreshAccessToken(@NotNull OauthToken token, boolean force) {
        log.debug("Refreshing access token (force: {})", force);

        if (!token.shouldRefresh() && !force) {
            log.debug("Access token does not need to be refreshed yet.");
            return;
        }

        synchronized (this) {
            if (!token.shouldRefresh() && !force) {
                log.debug("Access token does not need to be refreshed yet.");
                return;
            }

            JsonBrowser json = createNewAccessToken(token);
            updateTokens(token, json);
            log.info("YouTube access token refreshed successfully");
            // whilst perhaps not best policy, tokens are logged for indirect users (Lavalink), where it's not convenient to view these
            // through anything but the logs.
            log.debug("YouTube access token is {} and refresh token is {}. Access token expires in {} seconds.", token.getAccessToken(), token.getRefreshToken(), json.get("expires_in").asLong(300));
        }
    }


    /**
     * Executes the HTTP request to refresh the access token and returns the response.
     *
     * @param token The token to use for generating an access token.
     * @return The JSON response as a JsonObject.
     */
    public JsonBrowser createNewAccessToken(@NotNull OauthToken token) {
        OauthClient client = token.getClientType();

        // @formatter:off
        String requestJson = JsonWriter.string()
            .object()
                .value("client_id", client.getClientId())
                .value("client_secret", client.getClientSecret())
                .value("refresh_token", token.getRefreshToken())
                .value("grant_type", "refresh_token")
            .end()
            .done();
        // @formatter:on

        HttpPost request = new HttpPost("https://www.youtube.com/o/oauth2/token");
        StringEntity entity = new StringEntity(requestJson, ContentType.APPLICATION_JSON);
        request.setEntity(entity);

        try (HttpInterface httpInterface = getHttpInterface();
             CloseableHttpResponse response = httpInterface.execute(request)) {
            HttpClientTools.assertSuccessWithContent(response, "oauth2 token fetch");
            JsonBrowser parsed = JsonBrowser.parse(response.getEntity().getContent());

            if (!parsed.get("error").isNull()) {
                throw new RuntimeException("Refreshing access token returned error " + parsed.get("error").text());
            }

            return parsed;
        } catch (IOException e) {
            throw ExceptionTools.toRuntimeException(e);
        }
    }

    private void updateTokens(@NotNull OauthToken token, @NotNull JsonBrowser json) {
        JsonBrowser newRefreshToken = json.get("refresh_token");

        long tokenLifespan = json.get("expires_in").asLong(300);
        String tokenType = json.get("token_type").text();
        String accessToken = json.get("access_token").text();
        String refreshToken = newRefreshToken.isNull() ? token.getRefreshToken() : newRefreshToken.text();
        long tokenExpires = System.currentTimeMillis() + (tokenLifespan * 1000) - 60000;

        token.setAccessToken(accessToken, tokenType, tokenExpires);

        log.debug("OAuth access token is {} and refresh token is {}. Access token expires in {} seconds.", accessToken, refreshToken, tokenLifespan);
    }

    public void applyToken(@NotNull HttpUriRequest request, @NotNull OauthClient client) {
        OauthToken token = getToken(client);

        if (token == null) {
            return;
        }

        if (token.shouldRefresh()) {
            log.debug("Access token has expired, refreshing...");

            try {
                refreshAccessToken(token, false);
            } catch (Throwable t) {
                if (++fetchErrorLogCount <= 3) {
                    // log fetch errors up to 3 consecutive times to avoid spamming logs. in theory requests can still be made
                    // without an access token, but they are less likely to succeed. regardless, we shouldn't bloat a
                    // user's logs just in case YT changed something and broke oauth integration.
                    log.error("Refreshing YouTube access token failed", t);
                } else {
                    log.debug("Refreshing YouTube access token failed", t);
                }

                // retry in 15 seconds to avoid spamming YouTube with requests.
                token.deferTokenRefresh();
                return;
            }

            fetchErrorLogCount = 0;
        }

        // check again to ensure updating worked as expected.
        if (token.isValid()) {
            String headerValue = String.format("%s %s", token.getTokenType(), token.getAccessToken());
            log.debug("Using oauth authorization header with value \"{}\"", headerValue);
            request.setHeader("Authorization", headerValue);
        }
    }

    public void applyToken(@NotNull HttpUriRequest request, @NotNull String token) {
        request.setHeader("Authorization", String.format("%s %s", "Bearer", token));
    }

    @NotNull
    private HttpInterface getHttpInterface() {
        HttpInterface httpInterface = httpInterfaceManager.getInterface();
        httpInterface.getContext().setAttribute(OAUTH_FETCH_CONTEXT_ATTRIBUTE, true);
        return httpInterface;
    }
}
