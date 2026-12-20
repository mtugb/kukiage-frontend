package com.kukiage.client.client.screens;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.kukiage.client.client.ServerListScreen;
import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;

public class TitleScreenModifier{
	private final static String SERVER_MANAGER_BTN_LABEL = "server manager";
	public static void modify(Minecraft client, Screen screen){
		//既存ウェジットの取得
			final List<AbstractWidget> buttons = Screens.getWidgets(screen);
			
			//Mulyiplaerボタンを探す
			Button multiplayerButton = null;

			for(AbstractWidget widget : buttons){
				if(widget instanceof Button button && button.getMessage().equals(Component.translatable("menu.multiplayer"))){
					multiplayerButton = button;
					break;
				}
			}

            //もしMultiplayerが見つからなかったら何もしない
			if(multiplayerButton == null){
				return;
			}

		    //既存ボタンの位置とサイズを取得
		    int x = multiplayerButton.getX();
		    int y = multiplayerButton.getY();
			int width = multiplayerButton.getWidth();
			int height = multiplayerButton.getHeight();
		    //ボタン間の余白
			int gap = 4;
		    //新しいボタンの幅
		    int newWidth = (width - gap)/2;
			//既存のMultiplayerボタンの幅を変更
			multiplayerButton.setWidth(newWidth);

			//Server managerボタンの生成
			Button serverManagerButton = Button.builder(
				Component.literal(TitleScreenModifier.SERVER_MANAGER_BTN_LABEL),
				TitleScreenModifier::onServerManagerBtnPress
			).bounds(
				x + newWidth + gap,
				y,
				width - newWidth - gap,
				height
			).build();

			//タイトル画面にボタンを登録
			buttons.add(serverManagerButton);
			// buttons.add(ここに作ったボタン);
	}

	private static void onServerManagerBtnPress(AbstractButton button) {
		button.active = false;
		button.setMessage(Component.literal("ログイン中..."));
		new Thread(() -> {
			var client = BackendClient.getInstance();
			try {
				client.signin();
				var minecraft = Minecraft.getInstance();
				minecraft.execute((() -> minecraft
						.setScreenAndShow(new ServerListScreen(Component.literal("サーバー一覧画面")))));
				changeBtnMsgSafely(button, TitleScreenModifier.SERVER_MANAGER_BTN_LABEL, true);
			} catch (BackendException e) {
				changeBtnMsgSafely(button, "バックエンドエラー(ログ見て)", true);
				LOGGER.warn(e.getMessage());
			} catch (InterruptedException _) {
				changeBtnMsgSafely(button, "処理が中断されました", true);
			}
		}).start();
	}

	private static void changeBtnMsgSafely(AbstractButton button, String message, boolean active) {
		Minecraft.getInstance().execute(() -> {
			button.setMessage(Component.literal(message));
			button.active = active;
		});
	}
}

        	
