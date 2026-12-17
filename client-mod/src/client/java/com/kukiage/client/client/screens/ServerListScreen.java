private void authenticate() {
    MinecraftClient client = MinecraftClient.getInstance();

    UUID uuid = client.getSession().getUuidOrNull();

    if (uuid == null) {
        showError("UUIDを取得できませんでした");
        return;
    }

    AuthService.login(uuid.toString())
        .whenComplete((token, error) -> {
            client.execute(() -> {
                if (client.currentScreen != this) {
                    return;
                }

                if (error != null || token == null || token.isBlank()) {
                    showError("認証に失敗しました");
                    return;
                }

                SessionManager.setToken(token);

                // 認証成功時に画面遷移
                client.setScreen(new ServerListScreen(this));
            });
        });
}