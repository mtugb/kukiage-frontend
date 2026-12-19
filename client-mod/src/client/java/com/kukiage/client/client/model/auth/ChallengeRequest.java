package com.kukiage.client.client.model.auth;

public record ChallengeRequest(String uuid){}
/*以下と同義
public final class ChallengeRequest {
    private final String uuid;

    public ChallengeRequest(String uuid) {
        this.uuid = uuid;
    }

    public String uuid() {
        return uuid;
    }
}
*/
