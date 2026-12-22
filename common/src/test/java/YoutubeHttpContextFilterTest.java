import com.sedmelluq.discord.lavaplayer.tools.io.HttpClientTools;
import com.sedmelluq.discord.lavaplayer.tools.io.HttpInterfaceManager;
import dev.lavalink.youtube.clients.skeleton.Client;
import dev.lavalink.youtube.http.YoutubeAccessTokenTracker;
import dev.lavalink.youtube.http.YoutubeHttpContextFilter;
import dev.lavalink.youtube.oauth.InjectedToken;
import dev.lavalink.youtube.oauth.OauthClient;
import dev.lavalink.youtube.oauth.YoutubeOauth2Handler;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;

import static dev.lavalink.youtube.oauth.OauthConstants.OAUTH_INJECT_CONTEXT_ATTRIBUTE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class YoutubeHttpContextFilterTest {
    @Test
    void appliesOnlyTheSelectedClientTokenToThePlayerRequest() throws IOException {
        try (HttpInterfaceManager manager = HttpClientTools.createDefaultThreadLocalManager()) {
            YoutubeHttpContextFilter filter = new YoutubeHttpContextFilter();
            filter.setTokenTracker(new YoutubeAccessTokenTracker(manager));
            filter.setOauth2Handler(new YoutubeOauth2Handler(manager));

            HttpClientContext context = HttpClientContext.create();
            ArrayList<InjectedToken> tokens = new ArrayList<>();
            tokens.add(new InjectedToken(OauthClient.TV, "test-tv"));
            tokens.add(new InjectedToken(OauthClient.VR, "test-vr"));
            context.setAttribute(OAUTH_INJECT_CONTEXT_ATTRIBUTE, tokens);
            context.setAttribute(Client.OAUTH_CLIENT_TYPE_ATTRIBUTE, OauthClient.VR);

            HttpPost search = new HttpPost(Client.SEARCH_URL);
            filter.onRequest(context, search, false);
            assertFalse(search.containsHeader("Authorization"));

            HttpPost player = new HttpPost(Client.PLAYER_URL);
            filter.onRequest(context, player, false);
            assertNotNull(player.getFirstHeader("Authorization"));
            assertEquals("Bearer test-vr", player.getFirstHeader("Authorization").getValue());

            HttpPost next = new HttpPost(Client.PLAYER_URL);
            filter.onRequest(context, next, false);
            assertFalse(next.containsHeader("Authorization"));
        }
    }
}
