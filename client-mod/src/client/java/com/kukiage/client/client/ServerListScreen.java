package com.kukiage.client.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;
import com.kukiage.client.client.network.HelperSession;
import com.kukiage.client.client.network.MemberInfo;
import com.kukiage.client.client.network.ServerInfo;
import com.kukiage.client.client.screens.JoiningScreen;
import com.kukiage.client.client.screens.ServerControlPanelScreen;
import com.kukiage.client.client.screens.ServerCreateScreen;

import static com.kukiage.client.KukiageClientMod.LOGGER;

public class ServerListScreen extends Screen {
	private static final int MAX_VISIBLE_SLOTS = 4;

	private final List<ServerEntry> servers = new ArrayList<>();
	private final List<Button> serverSlotButtons = new ArrayList<>();

	private Button joinServerButton;
	private Button editServerButton;
	private int selectedIndex = -1;
	private boolean listVisible = false;

	public ServerListScreen(Component title) {
		super(title);
		refreshServerList();
	}

	@Override
	protected void init() {
		this.serverSlotButtons.clear();

		int buttonHeight = 20;
		int bottomMargin = 10;
		int buttonY = this.height - buttonHeight - bottomMargin;
		int sideMargin = 12;

		// Bottom-left: Back to Title Screen
		int titleButtonWidth = 80;
		Button titleScreenButton = Button.builder(Component.literal("Title Screen"), btn -> onClose())
				.bounds(sideMargin, buttonY, titleButtonWidth, buttonHeight).build();

		// Bottom-right: Refresh aligned with bottom row
		int refreshWidth = 64;
		int refreshX = this.width - refreshWidth - sideMargin;
		Button refreshButton = Button.builder(Component.literal("Refresh"), btn -> refreshServerList())
				.bounds(refreshX, buttonY, refreshWidth, buttonHeight)
				.build();

		// Center bottom pair: Join Server & Add Server
		int buttonGap = 16;
		int availableCenterWidth = Math.max(120,
				(refreshX - (sideMargin + titleButtonWidth + buttonGap)) - buttonGap);
		int buttonWidth = Math.min(150, (availableCenterWidth - buttonGap) / 2);
		int centerSpan = buttonWidth * 2 + buttonGap;
		int firstButtonX = (this.width - centerSpan) / 2;

		this.joinServerButton = Button.builder(Component.literal("Join Server"), btn -> {
			if (hasValidSelection()) {
				ServerEntry chosen = this.servers.get(this.selectedIndex);
				LOGGER.info("Joining server: {} ({})", chosen.serverInfo.Name, chosen.serverInfo.ID);
				Minecraft.getInstance().setScreenAndShow(new JoiningScreen(chosen.serverInfo));
				HelperSession.start(chosen.serverInfo.ID);
			}
		}).bounds(firstButtonX, buttonY, buttonWidth, buttonHeight).build();

		Button addServerButton = Button.builder(Component.literal("Add Server"), btn -> {
			LOGGER.info("Opening Add Server popup");
			Minecraft.getInstance().gui.setScreen(
					new ServerCreateScreen());
		}).bounds(firstButtonX + buttonWidth + buttonGap, buttonY, buttonWidth, buttonHeight).build();

		// Left side: Edit & Delete (trash bin) for the currently selected server
		int sideActionWidth = 64;
		int sideActionGap = 6;
		int sideActionTopY = Math.max(36, (this.height - (buttonHeight * 2 + sideActionGap)) / 2);

		this.editServerButton = Button.builder(Component.literal("Edit"), btn -> openEditPopup())
				.bounds(sideMargin, sideActionTopY, sideActionWidth, buttonHeight)
				.tooltip(Tooltip.create(Component.literal("Edit selected server")))
				.build();

		this.addRenderableWidget(titleScreenButton);
		this.addRenderableWidget(this.joinServerButton);
		this.addRenderableWidget(addServerButton);
		this.addRenderableWidget(refreshButton);
		this.addRenderableWidget(this.editServerButton);

		// Four fixed server slots stacked from the top in the center
		int slotWidth = 260;
		int slotHeight = 28;
		int slotGap = 6;
		int totalListHeight = (slotHeight * MAX_VISIBLE_SLOTS) + (slotGap * (MAX_VISIBLE_SLOTS - 1));
		int listX = (this.width - slotWidth) / 2;
		int startY = Math.max(24, (this.height - totalListHeight) / 2);

		for (int i = 0; i < MAX_VISIBLE_SLOTS; i++) {
			final int slotIndex = i;
			Button slotButton = Button.builder(Component.empty(), btn -> {
				if (slotIndex < this.servers.size()) {
					this.selectedIndex = slotIndex;
					updateActionStates();
				}
			}).bounds(listX, startY + i * (slotHeight + slotGap), slotWidth, slotHeight).build();

			this.serverSlotButtons.add(slotButton);
			this.addRenderableWidget(slotButton);
		}

		updateSlotWidgets();
		updateActionStates();
	}

	private void openEditPopup() {
		if (!hasValidSelection()) {
			return;
		}
		ServerEntry current = this.servers.get(this.selectedIndex);
		Minecraft.getInstance().gui.setScreen(
				new ServerControlPanelScreen(current.serverInfo));
	}

	private void refreshServerList() {
		// this.servers.addAll(reloaded);
		new Thread(() -> {
			try {
				var serverInfos = BackendClient.getInstance().fetchServers();
				Minecraft.getInstance().execute(() -> {
					this.servers.clear();
					for (ServerInfo serverInfo : serverInfos) {
						this.servers.add(new ServerEntry(serverInfo));
					}
					if (this.selectedIndex >= this.servers.size()) {
						this.selectedIndex = this.servers.isEmpty() ? -1 : 0;
					}

					this.listVisible = true;
					updateSlotWidgets();
					updateActionStates();
				});
			} catch (BackendException _) {
			} catch (InterruptedException _) {
			}
		}).start();

	}

	private void updateSlotWidgets() {
		for (int i = 0; i < MAX_VISIBLE_SLOTS; i++) {
			Button slot = this.serverSlotButtons.get(i);
			if (!this.listVisible || i >= this.servers.size()) {
				slot.visible = false;
				slot.active = false;
				slot.setMessage(Component.empty());
			} else {
				ServerEntry entry = this.servers.get(i);
				String prefix = (i == this.selectedIndex) ? "> " : "";
				// var members = BackendClient.getInstance().fetchMembers(entry.serverInfo.ID);
				// String ownerName= "unknown player";
				// for (MemberInfo memberInfo : members) {
				// 	var userName = memberInfo.Account.Username;
				// 	if(userName.equals(entry.serverInfo.OwnerID))
				// 		ownerName = userName;
				// }
				slot.setMessage(Component.literal(
						prefix + entry.serverInfo.Name));
				slot.visible = true;
				slot.active = true;
			}
		}
	}

	private void updateActionStates() {
		boolean hasSelection = hasValidSelection();
		this.joinServerButton.active = this.listVisible && hasSelection;
		this.editServerButton.active = this.listVisible && hasSelection;
	}

	private boolean hasValidSelection() {
		return this.selectedIndex >= 0 && this.selectedIndex < this.servers.size();
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(new TitleScreen());
	}

	private record ServerEntry(ServerInfo serverInfo) {
	}
}
