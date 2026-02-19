package gregochr.hue.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;

public class HueBridgeClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(HueBridgeClient.class);
    private static final int SCENE_TRANSITION_DURATION_10_SECONDS = 10000;
    private static final String RECALL_ACTIVE_BODY =
            "{\"recall\":{\"action\":\"active\",\"duration\":" + SCENE_TRANSITION_DURATION_10_SECONDS + "}}";

    private final String hubId;
    private final String appKey;
    private final HttpClient httpClient;

    public HueBridgeClient(String hubId, String appKey, HttpClient httpClient) {
        this.hubId = hubId;
        this.appKey = appKey;
        this.httpClient = httpClient;
    }

    public static HueBridgeClient create(String hubId, String appKey) {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
            }}, null);

            HttpClient client = HttpClient.newBuilder()
                    .sslContext(sslContext)
                    .build();

            return new HueBridgeClient(hubId, appKey, client);
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new IllegalStateException("Failed to create trust-all SSL context", e);
        }
    }

    public boolean activateScene(String sceneId) {
        try {
            LOGGER.info("[ Turning sceneId: {} ]", sceneId);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://%s/clip/v2/resource/scene/%s".formatted(hubId, sceneId)))
                    .header("hue-application-key", appKey)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(RECALL_ACTIVE_BODY))
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

            LOGGER.info("[ Hue sceneId response: {} ]", response.statusCode());
            return response.statusCode() == 200;
        } catch (Exception e) {
            LOGGER.warn("Hue scene activation failed (sceneId: {}): {}", sceneId, e.getMessage());
            return false;
        }
    }

    public boolean testConnection() {
        try {
            LOGGER.debug("Testing Hue bridge connection: {}", hubId);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://%s/clip/v2/resource/bridge".formatted(hubId)))
                    .header("hue-application-key", appKey)
                    .GET()
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

            boolean connected = response.statusCode() >= 200 && response.statusCode() < 300;
            LOGGER.debug("Hue bridge connection test: {}", connected ? "SUCCESS" : "FAILED");
            return connected;
        } catch (Exception e) {
            LOGGER.warn("Hue bridge connection test failed: {}", e.getMessage());
            return false;
        }
    }

    public String getResources() {
        try {
            LOGGER.info("[ Fetching all Hue resources from hub: {} ]", hubId);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://%s/clip/v2/resource".formatted(hubId)))
                    .header("hue-application-key", appKey)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("[ Hue resource response status: {} ]", response.statusCode());
            return response.body();
        } catch (Exception e) {
            LOGGER.warn("Hue resource fetch failed: {}", e.getMessage());
            return null;
        }
    }

    public String getHubId() {
        return hubId;
    }

    public String getAppKey() {
        return appKey;
    }
}
