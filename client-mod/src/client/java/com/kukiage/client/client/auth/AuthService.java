package com.kukiage.client.client.auth;

import com.kukiage.client.client.api.AuthApi;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;//非同期処理のためののクラス


//ログインメソッド
public final class AuthService{

    public static CompletableFuture<String> login(UUID player){

        String uuid = player.toString();

        return AuthApi.requestChallenge(uuid).thenCompose(ch ->{  //chはrequestChallemgeで得られたChallengeResponseインスタンスとなる」

            if(ch== null || missing(ch.challenge())|| missing(ch.token()) ){
                 throw new IllegalStateException(
                    "Invalid challenge"
                 );
            }
             
            //今後ここにMinecraftの本人確認処理を追加。

            return AuthApi.confirm(uuid,ch.token());
        })
        .thenApply(result->{  //resultは前の処理結果

            if(result==null||missing(result.token())){
                throw new IllegalStateException(
                    "Invalid session"
                );
            }

            return result.token();
        });
    }

        private static boolean missing(String value){
            return value == null||value.isBlank();
        }
    
}

