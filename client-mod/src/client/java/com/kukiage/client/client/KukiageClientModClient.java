package com.kukiage.client.client;

import java.util.List;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import com.kukiage.client.client.screens.TitleScreenModifier;

public class KukiageClientModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ScreenEvents.AFTER_INIT.register(this::afterInitScreen);
	}
	private void afterInitScreen(Minecraft client, Screen screen, int windowWidth, int windowHeight) {
		// もし:一番最初の画面だったら
		if (screen instanceof TitleScreen) {
			TitleScreenModifier.modify(client,screen);
		}

	}




}