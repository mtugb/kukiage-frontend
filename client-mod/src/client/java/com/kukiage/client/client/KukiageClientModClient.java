package com.kukiage.client.client;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.util.List;

import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;
import com.kukiage.client.client.screens.DebugScreen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import com.kukiage.client.client.screens.TitleScreenModifier;

public class KukiageClientModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as
		// rendering.
		ScreenEvents.AFTER_INIT.register(this::afterInitScreen);
	}

	private void afterInitScreen(Minecraft client, Screen screen, int windowWidth, int windowHeight) {
		// もし:一番最初の画面だったら
		if (screen instanceof TitleScreen) {
			final List<AbstractWidget> buttons = Screens.getWidgets(screen);
			var debugBtn = Button.builder(Component.literal("ログインしてデバッグスクリーンへ"), this::onDebugBtnPress)
					.build();
			buttons.add(debugBtn);
			TitleScreenModifier.modify(client,screen);
		}

	}

	private void onDebugBtnPress(AbstractButton button) {
		button.active = false;
		button.setMessage(Component.literal("ログイン中..."));
		new Thread(() -> {
			var client = BackendClient.getInstance();
			try {
				client.signin();
				var minecraft = Minecraft.getInstance();
				minecraft.execute((() -> minecraft
						.setScreenAndShow(new DebugScreen(Component.literal("デバッグ画面")))));
				changeBtnMsgSafely(button, "ログインしてデバッグスクリーンへ", true);
			} catch (BackendException e) {
				changeBtnMsgSafely(button, "バックエンドエラー(ログ見て)", true);
				LOGGER.warn(e.getMessage());
			} catch (InterruptedException _) {
				changeBtnMsgSafely(button, "処理が中断されました", true);
			}
		}).start();
	}

	private void changeBtnMsgSafely(AbstractButton button, String message, boolean active) {
		Minecraft.getInstance().execute(() -> {
			button.setMessage(Component.literal(message));
			button.active = active;
		});
	}
}



