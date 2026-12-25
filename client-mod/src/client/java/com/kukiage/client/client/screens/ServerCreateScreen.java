package com.kukiage.client.client.screens;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import com.kukiage.client.client.ServerListScreen;
import com.kukiage.client.client.math.PercentCoordinater;
import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * ServerCreateScreen
 */
public class ServerCreateScreen extends Screen {
	String serverNameValue = "";
	boolean eulaAgreed = false;
	AbstractButton confirmBtn; 
	PercentCoordinater pc;
	public ServerCreateScreen() {
		super(Component.literal("サーバーを作成"));
	}

	@Override
	protected void init() {
		this.pc = new PercentCoordinater(this.width, this.height);

		// TextArea
		var serverNameInput = new EditBox(this.font, pc.cx(200), pc.y(30), 200, 30, Component.literal("サーバーの名前"));
		serverNameInput.setValue(this.serverNameValue);
		serverNameInput.setHint(Component.literal("サーバーの名前"));
		serverNameInput.setResponder(text->{
			serverNameValue = text;
		});

		// Checkbox(Eura同意用)
		var agreeCheckbox = Checkbox.builder(Component.literal("EULAに同意する"), this.font)
                .pos(pc.x(30), pc.y(60))
                .onValueChange((checkbox, checked) -> {
			eulaAgreed = checked;
			this.confirmBtn.active = checked;
		})
		.selected(eulaAgreed)
                .build();

		// Button
		this.confirmBtn = Button.builder(Component.literal("この名前で作成"), this::onServerCreateBtnPress).bounds(pc.cx(120), pc.y(70), 120, 20).build();
		this.confirmBtn.active = eulaAgreed;
		this.addRenderableWidget(confirmBtn);
		this.addRenderableWidget(agreeCheckbox);
		this.addRenderableWidget(serverNameInput);


	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		// Minecraft doesn't have a "label" widget, so we'll have to draw our own text.
		// We'll subtract the font height from the Y position to make the text appear
		// above the button.
		// Subtracting an extra 10 pixels will give the text some padding.
		// font, text, x, y, color, hasShadow
		// graphics.text(this.font, "Special Button", 40, 40 - this.font.lineHeight -
		// 10, 0xFFFFFFFF, true);

	}


	@Override
	public void resize(int width, int height) {
	    super.resize(width, height);
	    pc.onScreenResize(width, height);
	}

	private void onServerCreateBtnPress(AbstractButton button) {
		button.active = false;
		button.setMessage(Component.literal("作成中..."));
		new Thread(() -> {
			var client = BackendClient.getInstance();
			try {
				client.createServerAndGetServerInfo(this.serverNameValue);
				var minecraft = Minecraft.getInstance();
				minecraft.execute((() -> minecraft
						.setScreenAndShow(new ServerListScreen(Component.literal("サーバー一覧画面")))));
				changeBtnMsgSafely(button, "この内容で作成", true);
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
