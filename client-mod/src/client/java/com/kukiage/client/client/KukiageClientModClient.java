package com.kukiage.client.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class KukiageClientModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof TitleScreen) {
				int buttonWidth = 120;
				int buttonHeight = 20;
				int x = (scaledWidth - buttonWidth) / 2;
				int y = scaledHeight / 2 + 100;

				Button button = Button.builder(
						Component.literal("Server List"),
						clickedButton -> client.setScreenAndShow(new ServerListScreen(Component.literal("Server List"))))
						.bounds(x, y, buttonWidth, buttonHeight)
						.build();

				Screens.getWidgets(screen).add(button);
			}
		});
	}
}