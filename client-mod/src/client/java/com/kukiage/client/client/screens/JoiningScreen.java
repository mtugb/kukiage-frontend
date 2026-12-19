package com.kukiage.client.client.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.io.FileNotFoundException;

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
			case "available", "sync", "eula" -> "① データを準備中...";
			case "starting" -> "② サーバーを起動中...";
			case "started" -> "③ 参加中...";
			default -> "unknownState: "+state;
		};
		// graphics.text(this.font, textToShow, 40, 40 - this.font.lineHeight - 10,
		// 0xFFFFFFFF, true);
		graphics.centeredText(this.font, textToShow, pc.x(50), pc.cy(this.font.lineHeight), 0xFFFFFFFF);
	}

}
