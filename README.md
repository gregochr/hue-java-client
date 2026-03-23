# hue-java-client

Lightweight Java 17 client for the [Philips Hue Bridge CLIP v2 API](https://developers.meethue.com/develop/hue-api-v2/).
No Spring dependency — plain `java.net.http.HttpClient`.

## Installation

Published to GitHub Packages. Add the repository and dependency to your `pom.xml`:

```xml
<repositories>
    <repository>
        <id>github-gregochr</id>
        <name>GitHub Packages — gregochr</name>
        <url>https://maven.pkg.github.com/gregochr/hue-java-client</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>org.gregochr</groupId>
        <artifactId>hue-java-client</artifactId>
        <version>1.0.0</version>
    </dependency>
</dependencies>
```

GitHub Packages requires authentication even for public packages. Add this to your `~/.m2/settings.xml`:

```xml
<servers>
    <server>
        <id>github-gregochr</id>
        <username>YOUR_GITHUB_USERNAME</username>
        <password>YOUR_GITHUB_TOKEN</password>  <!-- needs read:packages scope -->
    </server>
</servers>
```

## Usage

```java
// Create a client (uses trust-all SSL — see note below)
HueBridgeClient client = HueBridgeClient.create("192.168.1.x", "your-application-key");

// Activate a scene
boolean success = client.activateScene("scene-uuid-here");

// Test bridge connectivity
boolean reachable = client.testConnection();

// Fetch all resources (lights, scenes, rooms, etc.) as raw JSON
String json = client.getResources();
```

For testing, inject a mock `HttpClient` via the constructor:

```java
HueBridgeClient client = new HueBridgeClient("hub-id", "app-key", mockHttpClient);
```

## API

| Method | Returns | Description |
|--------|---------|-------------|
| `HueBridgeClient.create(hubId, appKey)` | `HueBridgeClient` | Factory — creates client with trust-all SSL context |
| `new HueBridgeClient(hubId, appKey, httpClient)` | `HueBridgeClient` | Constructor — inject your own `HttpClient` |
| `activateScene(sceneId)` | `boolean` | Activates a scene with a 10-second transition. Returns `false` on error (never throws). |
| `testConnection()` | `boolean` | Returns `true` if the bridge responds with 2xx. |
| `getResources()` | `String` (JSON) | Returns all bridge resources as raw JSON, or `null` on error. |

## SSL Note

The Hue Bridge uses a self-signed certificate on the local LAN. `HueBridgeClient.create()` installs a trust-all `X509TrustManager` — **do not use this client to talk to untrusted hosts**. It is intentionally scoped to local network bridge communication only.

## Requirements

- Java 17+
- Philips Hue Bridge v2 (CLIP v2 API)
