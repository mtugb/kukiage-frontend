package com.kukiage.client.client.auth;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class MockAuthService {

    // trueで認証成功、falseで認証失敗
    private static final boolean SUCCESS = true;

    public static CompletableFuture<String> login(UUID uuid) {

        return CompletableFuture.supplyAsync(() -> {

            if (SUCCESS) {
                return "mock-session-token";
            }

            throw new IllegalStateException("Mock authentication failed");

        }, CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS));
    }
}