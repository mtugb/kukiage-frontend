package com.kukiage.client.client.screens;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static com.kukiage.client.KukiageClientMod.LOGGER;

/**
 * TemplateScreen
 */
public class TemplateScreen extends Screen {
	public TemplateScreen(Component title) {
		super(title);
	}

	@Override
	protected void init() {
		Button buttonWidget = Button.builder(Component.literal("Hello World"), (btn) -> {
			LOGGER.info("ボタンを押したときに出てくるメッセージ");
		}).bounds(40, 40, 120, 20).build();
		// x, y, width, height
		// It's recommended to use the fixed height of 20 to prevent rendering issues
		// with the button
		// textures.

		// Register the button widget.
		this.addRenderableWidget(buttonWidget);

	}



}
