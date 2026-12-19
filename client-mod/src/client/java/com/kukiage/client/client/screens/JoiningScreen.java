package com.kukiage.client.client.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.FileNotFoundException;

import com.kukiage.client.client.network.HelperClient;
import com.kukiage.client.client.network.ServerInfo;
import com.kukiage.client.client.math.PercentCoordinater;

/**
 * JoiningScreen
 */
public class JoiningScreen extends Screen {
	PercentCoordinater pc;
	
	public JoiningScreen(ServerInfo serverInfo) {
		super(Component.literal(serverInfo.Name + " に参加中..."));
	}

	@Override
	protected void init() {
		pc = new PercentCoordinater(this.width, this.height);
		Button buttonWidget = Button.builder(Component.literal("Hello World"), (btn) -> {
			LOGGER.info("ボタンを押したときに出てくるメッセージ");
		}).bounds(40, 40, 120, 20).build();
		this.addRenderableWidget(buttonWidget);
	}

	// @Override
	// public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
	// 	try {
	// 		var helperClient = new HelperClient("0");
	//
	// 	} catch (FileNotFoundException e) {
	// 		graphics.text(this.font, "Error: socket file was not found!", 0, 0, 0xFFAA0000);
	// 	}
	// 	super.extractRenderState(graphics, mouseX, mouseY, delta);
	//
	// 	// Minecraft doesn't have a "label" widget, so we'll have to draw our own text.
	// 	// We'll subtract the font height from the Y position to make the text appear
	// 	// above the button.
	// 	// Subtracting an extra 10 pixels will give the text some padding.
	// 	// font, text, x, y, color, hasShadow
	// 	graphics.text(this.font, "Special Button", 40, 40 - this.font.lineHeight - 10, 0xFFFFFFFF, true);
	// }

}
