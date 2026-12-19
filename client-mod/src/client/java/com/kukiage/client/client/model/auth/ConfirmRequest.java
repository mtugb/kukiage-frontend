package com.kukiage.client.client.model.auth;

public record ConfirmRequest(
    String uuid,
    String token
){}