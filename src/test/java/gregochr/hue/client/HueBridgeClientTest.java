package gregochr.hue.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("HueBridgeClient Tests")
public class HueBridgeClientTest {

    private static final String HUB_ID = "001788fffe7107c8";
    private static final String APP_KEY = "TestApplicationKey1234";

    @Mock
    private HttpClient mockHttpClient;

    @Mock
    private HttpResponse<Void> voidResponse;

    @Mock
    private HttpResponse<String> stringResponse;

    private HueBridgeClient client;

    @BeforeEach
    public void setUp() {
        client = new HueBridgeClient(HUB_ID, APP_KEY, mockHttpClient);
    }

    @DisplayName("activateScene sends PUT to correct URL")
    @Test
    @SuppressWarnings("unchecked")
    public void testActivateSceneSendsPutToCorrectUrl() throws Exception {
        when(voidResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        client.activateScene("scene-123");

        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockHttpClient).send(requestCaptor.capture(), any());

        HttpRequest captured = requestCaptor.getValue();
        assertEquals("PUT", captured.method());
        assertTrue(captured.uri().toString().contains(HUB_ID));
        assertTrue(captured.uri().toString().contains("/clip/v2/resource/scene/scene-123"));
    }

    @DisplayName("activateScene returns true on HTTP 200")
    @Test
    @SuppressWarnings("unchecked")
    public void testActivateSceneReturnsTrueOn200() throws Exception {
        when(voidResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        assertTrue(client.activateScene("scene-123"));
    }

    @DisplayName("activateScene returns false on HTTP 503")
    @Test
    @SuppressWarnings("unchecked")
    public void testActivateSceneReturnsFalseOn503() throws Exception {
        when(voidResponse.statusCode()).thenReturn(503);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        assertFalse(client.activateScene("scene-123"));
    }

    @DisplayName("activateScene returns false when exception is thrown")
    @Test
    @SuppressWarnings("unchecked")
    public void testActivateSceneReturnsFalseOnException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new java.io.IOException("Connection refused"));

        assertFalse(client.activateScene("scene-123"));
    }

    @DisplayName("activateScene sends hue-application-key header")
    @Test
    @SuppressWarnings("unchecked")
    public void testActivateSceneSendsAppKeyHeader() throws Exception {
        when(voidResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        client.activateScene("scene-123");

        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockHttpClient).send(requestCaptor.capture(), any());

        HttpRequest captured = requestCaptor.getValue();
        assertTrue(captured.headers().firstValue("hue-application-key").isPresent());
        assertEquals(APP_KEY, captured.headers().firstValue("hue-application-key").get());
    }

    @DisplayName("testConnection sends GET to /clip/v2/resource/bridge")
    @Test
    @SuppressWarnings("unchecked")
    public void testTestConnectionSendsGetToBridgeUrl() throws Exception {
        when(voidResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        client.testConnection();

        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockHttpClient).send(requestCaptor.capture(), any());

        HttpRequest captured = requestCaptor.getValue();
        assertEquals("GET", captured.method());
        assertTrue(captured.uri().toString().endsWith("/clip/v2/resource/bridge"));
    }

    @DisplayName("testConnection returns true on HTTP 200")
    @Test
    @SuppressWarnings("unchecked")
    public void testTestConnectionReturnsTrueOn200() throws Exception {
        when(voidResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        assertTrue(client.testConnection());
    }

    @DisplayName("testConnection returns false on HTTP 503")
    @Test
    @SuppressWarnings("unchecked")
    public void testTestConnectionReturnsFalseOn503() throws Exception {
        when(voidResponse.statusCode()).thenReturn(503);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(voidResponse);

        assertFalse(client.testConnection());
    }

    @DisplayName("testConnection returns false when exception is thrown")
    @Test
    @SuppressWarnings("unchecked")
    public void testTestConnectionReturnsFalseOnException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new java.io.IOException("Connection refused"));

        assertFalse(client.testConnection());
    }

    @DisplayName("getResources sends GET to /clip/v2/resource")
    @Test
    @SuppressWarnings("unchecked")
    public void testGetResourcesSendsGetToResourceUrl() throws Exception {
        when(stringResponse.statusCode()).thenReturn(200);
        when(stringResponse.body()).thenReturn("{\"data\":[]}");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(stringResponse);

        client.getResources();

        ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockHttpClient).send(requestCaptor.capture(), any());

        HttpRequest captured = requestCaptor.getValue();
        assertEquals("GET", captured.method());
        assertTrue(captured.uri().toString().endsWith("/clip/v2/resource"));
    }

    @DisplayName("getResources returns response body")
    @Test
    @SuppressWarnings("unchecked")
    public void testGetResourcesReturnsBody() throws Exception {
        String expectedBody = "{\"data\":[]}";
        when(stringResponse.statusCode()).thenReturn(200);
        when(stringResponse.body()).thenReturn(expectedBody);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(stringResponse);

        assertEquals(expectedBody, client.getResources());
    }

    @DisplayName("getResources returns null when exception is thrown")
    @Test
    @SuppressWarnings("unchecked")
    public void testGetResourcesReturnsNullOnException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new java.io.IOException("Connection refused"));

        assertNull(client.getResources());
    }

    @DisplayName("getHubId returns hubId")
    @Test
    public void testGetHubId() {
        assertEquals(HUB_ID, client.getHubId());
    }

    @DisplayName("getAppKey returns appKey")
    @Test
    public void testGetAppKey() {
        assertEquals(APP_KEY, client.getAppKey());
    }
}
