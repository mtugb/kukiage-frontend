package com.kukiage.client.client.api;

import com.kukiage.client.client.config.ApiConfig;
import com.google.gson.Gson;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

//HTTP通信の共通処理
final class ApiClient {

    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).build();
    
    
    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(ApiConfig.BASE_URL + path))
            .timeout(Duration.ofSeconds(10)).header("Accept", "application/json");
    }

    static <T> CompletableFuture<T> post(String path, Object body, Class<T> type) {
        return send(request(path).header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(body))).build(), type);
    }

    static <T> CompletableFuture<T> get(String path, String token, Class<T> type) {
        return send(request(path).header("Authorization", "Bearer " + token)
            .GET().build(), type);
    }

    private static <T> CompletableFuture<T> send(HttpRequest req, Class<T> type) {
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(res -> {
            if (res.statusCode() != 200)
                throw new IllegalStateException("HTTP " + res.statusCode());
            return JSON.fromJson(res.body(), type);
        });
    }
}