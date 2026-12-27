package example.legaltech;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class InfraiHttpClient {
    private final HttpClient http;
    private final String apiKey;
    private final String baseUrl;

    public InfraiHttpClient(String apiKey) {
        this.apiKey = apiKey;
        this.baseUrl = "https://api.infrai.cc";
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public List<String> listSessions(String userId) throws IOException, InterruptedException {
        String envelope = send("GET", "/v1/auth/session/list_for_user/" + encode(userId), "");
        List<String> ids = new ArrayList<>();
        int cursor = 0;
        while ((cursor = envelope.indexOf("session_id", cursor)) >= 0) {
            int colon = envelope.indexOf(':', cursor);
            int firstQuote = envelope.indexOf('"', colon + 1);
            int secondQuote = envelope.indexOf('"', firstQuote + 1);
            if (colon < 0 || firstQuote < 0 || secondQuote < 0) break;
            ids.add(envelope.substring(firstQuote + 1, secondQuote));
            cursor = secondQuote + 1;
        }
        return ids;
    }

    public void revokeSession(String sessionId) throws IOException, InterruptedException {
        String body = "{\"session_id\":\"" + json(sessionId) + "\"}";
        send("POST", "/v1/auth/session/revoke/" + encode(sessionId), body);
    }

    public void revokeAccountKey(String accountKeyId) throws IOException, InterruptedException {
        send("DELETE", "/v1/account/keys/revoke/" + encode(accountKeyId), "");
    }

    private String send(String method, String path, String body) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .method(method, body.isEmpty() ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) {
                throw new IOException("Infrai request rejected: " + envelope);
            }
            if (response.statusCode() == 429 && attempt < 3) {
                long retryAfter = response.headers().firstValue("Retry-After").map(Long::parseLong)
                        .orElse(1L << attempt);
                Thread.sleep(Math.max(1L, retryAfter) * 1000L);
                continue;
            }
            if (response.statusCode() >= 400) {
                throw new IOException("Infrai HTTP response: " + response.statusCode());
            }
            return envelope;
        }
        throw new IOException("Infrai request did not complete");
    }

    private static String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}
