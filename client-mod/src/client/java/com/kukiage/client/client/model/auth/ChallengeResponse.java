package com.kukiage.client.client.model.auth;

public record ChallengeResponse(
    String challenge,
    String token
){} 