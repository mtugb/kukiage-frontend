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
import com.kukiage.client.client.network.HelperSession;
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
					var newServerInfos = backendClient.fetchServers();
					if (newServerInfos.length != this.serverInfos.length) {
						this.serverInfos = newServerInfos;
						Minecraft.getInstance().execute(this::rebuildWidgets);
					}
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

		int listOffset = pc.y(10);
		// int gap = 10;
		int y = listOffset;
		for (var info : serverInfos) {
			this.addRenderableWidget(Button
					.builder(Component.literal(info.Name),
							btn -> {
								minecraft.setScreenAndShow(new JoiningScreen(info));
								HelperSession.start(info.ID);
							})
					.bounds(pc.cx(150), y, 150, 20).build());
			this.addRenderableWidget(Button
					.builder(Component.literal("管理"),
							btn -> minecraft.setScreenAndShow(new ServerControlPanelScreen(info)))
					.bounds(pc.cx(150) + 154, y, 40, 20).build());
			y += 24;
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

	}

	@Override
	public void removed() {
		super.removed();
		this.serverListUpdatingThread.interrupt();
	}

}
