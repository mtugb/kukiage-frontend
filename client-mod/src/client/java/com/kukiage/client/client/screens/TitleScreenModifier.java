package com.kukiage.client.client.screens;

import java.util.List;

import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.kukiage.client.client.handler.ServerManagerHandler;

public class TitleScreenModifier{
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
				Component.literal("Server manager"),
				button ->{
					System.out.println("Server manager clicked");
					ServerManagerHandler.open(screen,button);
				}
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
}

        	