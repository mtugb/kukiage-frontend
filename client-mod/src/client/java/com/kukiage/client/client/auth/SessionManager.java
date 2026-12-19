package com.kukiage.client.client.auth;

import java.util.UUID;

public final class SessionManager{

    private final UUID player;
    private final String token;

    public SessionManager(UUID player, String token){
        this.player = player;
        this.token = token;
    }

    public String tokenFor(UUID current){

        if(!player.equals(current)){
            throw new IllegalStateException("Account changed");
        }

        return token;
    }
}