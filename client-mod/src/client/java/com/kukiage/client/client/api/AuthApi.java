package com.kukiage.client.client.api;

import com.kukiage.client.client.model.auth.*;

import java.util.concurrent.CompletableFuture;

public final class AuthApi{

    //認証チャレンジを取得
    public static CompletableFuture<ChallengeResponse>
       requestChallenge(String uuid){
        return ApiClient.post(
            //エンドポイント
            "/auth/challenge",
            //受信したデータをクラスのインスタンスのフィールドに格納
            new ChallengeRequest(uuid),
            ChallengeResponse.class
        );
       }

       //認証確認
       public static CompletableFuture<ConfirmResponse>
         confirm(String uuid,String temporaryToken){

            return ApiClient.post(
                "/aut/confirm",
                new ConfirmRequest(uuid, temporaryToken),
                ConfirmResponse.class
            );
         }

}