package com.kukiage.client.client;

import com.kukiage.client.client.network.HelperSession;
import com.kukiage.client.client.screens.TitleScreenModifier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public class KukiageClientModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as
		// rendering.
		ScreenEvents.AFTER_INIT.register(this::afterInitScreen);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> HelperSession.stop());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HelperSession.stop());
	}

	private void afterInitScreen(Minecraft client, Screen screen, int windowWidth, int windowHeight) {
		// もし:一番最初の画面だったら
		if (screen instanceof TitleScreen) {
			TitleScreenModifier.modify(client, screen);
		}

	}

}
