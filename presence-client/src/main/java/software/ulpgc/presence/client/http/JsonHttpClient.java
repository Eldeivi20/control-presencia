package software.ulpgc.presence.client.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presence.client.BackendRejectedRequestException;
import software.ulpgc.presence.client.BackendUnavailableException;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

final class JsonHttpClient {
    private static final Duration CONNECTION_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    private static final String JSON = "application/json";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(CONNECTION_TIMEOUT).build();
    private final Gson gson = ClientJson.gson();
    private final URI baseUri;

    JsonHttpClient(URI baseUri) {
        this.baseUri = baseUri;
    }

    <T> T get(String path, Type responseType) {
        return send(requestTo(path).GET().build(), responseType);
    }

    <T> T post(String path, Object body, Type responseType) {
        HttpRequest request = requestTo(path)
                .header("Content-Type", JSON)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body), StandardCharsets.UTF_8))
                .build();
        return send(request, responseType);
    }

    private HttpRequest.Builder requestTo(String path) {
        return HttpRequest.newBuilder(URI.create(baseUri + path))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", JSON);
    }

    private <T> T send(HttpRequest request, Type responseType) {
        HttpResponse<String> response = exchange(request);
        if (!isSuccessful(response)) throw rejectionFrom(response);
        return gson.fromJson(response.body(), responseType);
    }

    private HttpResponse<String> exchange(HttpRequest request) {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new BackendUnavailableException(baseUri, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BackendUnavailableException(baseUri, exception);
        }
    }

    private static boolean isSuccessful(HttpResponse<String> response) {
        return response.statusCode() >= 200 && response.statusCode() < 300;
    }

    private BackendRejectedRequestException rejectionFrom(HttpResponse<String> response) {
        ErrorResponse error = errorIn(response.body());
        return new BackendRejectedRequestException(response.statusCode(), error.error(), error.message());
    }

    private ErrorResponse errorIn(String body) {
        try {
            return Optional.ofNullable(gson.fromJson(body, ErrorResponse.class))
                    .filter(error -> error.error() != null)
                    .orElseGet(() -> ErrorResponse.unknown(body));
        } catch (JsonParseException exception) {
            return ErrorResponse.unknown(body);
        }
    }
}
