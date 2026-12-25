package com.kukiage.client.client.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.List;

import com.kukiage.client.client.network.HelperClient;
import com.kukiage.client.client.network.HelperSession;
import com.kukiage.client.client.network.ServerInfo;
import com.kukiage.client.client.math.PercentCoordinater;

/**
 * JoiningScreen
 */
public class JoiningScreen extends Screen {
	PercentCoordinater pc;
	ServerInfo serverInfo;

	public JoiningScreen(ServerInfo serverInfo) {
		super(Component.literal(serverInfo.Name + " に参加中..."));
		this.serverInfo = serverInfo;
	}

	@Override
	protected void init() {
		pc = new PercentCoordinater(this.width, this.height);
		Button buttonWidget = Button.builder(Component.literal("中断"), (btn) -> {
			HelperSession.stop();
		}).bounds(40, 40, 120, 20).build();
		this.addRenderableWidget(buttonWidget);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		var state = HelperSession.getLastState();
		String textToShow = switch (state) {
			case "empty", "connecting" -> "接続中...";
			case "available", "sync", "eula" -> "1/3 データを準備中...";
			case "starting" -> "2/3 サーバーを起動中...";
			case "started" -> "3/3 参加中...";

			// ROLE=USER
			case "hosted", "bridging" -> "1/2 ホストに接続中...";
			case "bridged" -> "2/2 参加中...";
			default -> "unknownState: " + state;
		};
		// graphics.text(this.font, textToShow, 40, 40 - this.font.lineHeight - 10,
		// 0xFFFFFFFF, true);
		graphics.centeredText(this.font, textToShow, pc.x(50), pc.cy(this.font.lineHeight) - pc.y(5),
				0xFFFFFFFF);
		var error = HelperSession.getErrorMessage();
		if (error != null)
			graphics.centeredText(this.font, error, pc.x(50), pc.cy(this.font.lineHeight) + pc.y(10),
					0xFFFF0000);
	}

	private boolean joined = false;

	// サーバーに参加する準備ができた状態のグループ
	private final HashSet<String> readyGroup = new HashSet<>(List.of("started", "bridged"));

	@Override
	public void tick() {
		super.tick();
		if (!joined && readyGroup.contains(HelperSession.getLastState())) {
			joined = true;
			String address = "127.0.0.1:" + HelperSession.getLastPort();
			ConnectScreen.startConnecting(this, Minecraft.getInstance(),
					ServerAddress.parseString(address),
					new ServerData(serverInfo.Name, address, ServerData.Type.OTHER),
					false, null);
		}
	}

}
