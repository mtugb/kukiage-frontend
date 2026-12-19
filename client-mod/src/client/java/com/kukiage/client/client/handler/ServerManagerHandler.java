package com.kukiage.client.client.handler;

import com.kukiage.client.client.auth.*;
import com.kukiage.client.client.screens.ServerListScreenTest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.UUID;

//認証からサーバー一覧ページへの遷移
public final class ServerManagerHandler {

    private static boolean busy;

    private static SessionManager session;

    public static void open(Screen parent, Button button) {

        // 二重リクエスト防止
        if (busy) return;

        Minecraft client = Minecraft.getInstance();
        UUID player = client.getUser().getProfileId();

        if (player == null) {
            button.setMessage(Component.literal("UUID取得失敗"));
            return;
        }

        // ローディング開始
        busy = true;
        button.active = false;
        button.setMessage(Component.literal("認証中…"));

        // 認証処理を呼び出す（現在はモック） バックエンド起動後は　AuthService.login(player)に変更
        MockAuthService.login(player)
            .whenCompleteAsync((token, error) -> {

                busy = false;
                button.active = true;
                button.setMessage(
                    Component.literal("Server Manager")
                );

                // 別の画面に移動していたら終了
                if (client.gui.screen()!= parent) {
                    return;
                }

                // 認証失敗
                if (error != null
                        || token == null
                        || token.isBlank()
                        || !player.equals(
                            client.getUser().getProfileId()
                        )) {

                    button.setMessage(
                        Component.literal("認証失敗・再試行")
                    );
                    return;
                }

                // セッション作成
                session = new SessionManager(player, token);
                System.out.println("認証成功");

                // サーバー一覧画面へ遷移
                client.gui.setScreen(new ServerListScreenTest());

            }, client);
    }
}