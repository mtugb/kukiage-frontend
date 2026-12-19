package com.kukiage.client.client.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static com.kukiage.client.KukiageClientMod.LOGGER;

import com.kukiage.client.client.math.PercentCoordinater;
import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;
import com.kukiage.client.client.network.ServerInfo;

/**
 * DebugScreen
 * ログイン後しかアクセスできない
 */
public class DebugScreen extends Screen {
	PercentCoordinater pc;
	Thread serverListUpdatingThread = null;

	public DebugScreen(Component title) {
		super(title);
		var backendClient = BackendClient.getInstance();
		this.serverListUpdatingThread = new Thread(() -> {
			while (true) {
				try {
					this.serverInfos = backendClient.fetchServers();
				} catch (BackendException e) {
					LOGGER.warn("サーバーリストの取得失敗(3秒後に再試行)");
				} catch (InterruptedException e) {
					LOGGER.info("fetch中に割り込みされ、終了しました");
					return;
				}
				try {
					Thread.sleep(3000);
				} catch (InterruptedException _) {
					LOGGER.info("３秒スリープ中に割り込みされ、終了しました");
					return;
				}
			}
		});
		serverListUpdatingThread.setDaemon(true);
		serverListUpdatingThread.start();
	}

	volatile ServerInfo[] serverInfos = new ServerInfo[] {};

	@Override
	protected void init() {
		this.pc = new PercentCoordinater(this.width, this.height);
		var minecraft = Minecraft.getInstance();
		Button buttonWidget = Button
				.builder(Component.literal("サーバーを作成"),
						(btn) -> minecraft.setScreenAndShow(new ServerCreateScreen()))
				.bounds(40, 40, Button.DEFAULT_WIDTH, Button.DEFAULT_HEIGHT).build();
		this.addRenderableWidget(buttonWidget);

	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		// Minecraft doesn't have a "label" widget, so we'll have to draw our own text.
		// We'll subtract the font height from the Y position to make the text appear
		// above the button.
		// Subtracting an extra 10 pixels will give the text some padding.
		// font, text, x, y, color, hasShadow
		int listOffset = pc.y(10);
		int gap = 10;
		// graphics.text(this.font, "Special Button", 40, 40 - this.font.lineHeight -10,
		// 0xFFFFFFFF, true);
		for (int i = 0; i < serverInfos.length; i++) {
			graphics.text(
					this.font,
					serverInfos[i].Name,
					pc.cx(this.font.width(serverInfos[i].Name)),
					listOffset + (gap + this.font.lineHeight) * i,
					0xFFFFFFFF,
					true //
			);
		}

	}

	@Override
	public void removed() {
		super.removed();
		this.serverListUpdatingThread.interrupt();
	}

}
