package com.kukiage.client.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static com.kukiage.client.KukiageClientMod.LOGGER;

public class ServerListScreen extends Screen {
	private static final int MAX_VISIBLE_SLOTS = 4;

	private final List<ServerEntry> servers = new ArrayList<>();
	private final List<Button> serverSlotButtons = new ArrayList<>();

	private Button joinServerButton;
	private Button editServerButton;
	private Button deleteServerButton;
	private int selectedIndex = -1;
	private boolean listVisible = false;

	public ServerListScreen(Component title) {
		super(title);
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
		int availableCenterWidth = Math.max(120, (refreshX - (sideMargin + titleButtonWidth + buttonGap)) - buttonGap);
		int buttonWidth = Math.min(150, (availableCenterWidth - buttonGap) / 2);
		int centerSpan = buttonWidth * 2 + buttonGap;
		int firstButtonX = (this.width - centerSpan) / 2;

		this.joinServerButton = Button.builder(Component.literal("Join Server"), btn -> {
			if (hasValidSelection()) {
				ServerEntry chosen = this.servers.get(this.selectedIndex);
				LOGGER.info("Joining server: {} ({})", chosen.name(), chosen.address());
			}
		}).bounds(firstButtonX, buttonY, buttonWidth, buttonHeight).build();

		Button addServerButton = Button.builder(Component.literal("Add Server"), btn -> {
			LOGGER.info("Opening Add Server popup");
			Minecraft.getInstance().gui.setScreen(
					new AddServerPopupScreen(this, null, null, this::addServerFromPopup)
			);
		}).bounds(firstButtonX + buttonWidth + buttonGap, buttonY, buttonWidth, buttonHeight).build();

		// Left side: Edit & Delete (trash bin) for the currently selected server
		int sideActionWidth = 64;
		int sideActionGap = 6;
		int sideActionTopY = Math.max(36, (this.height - (buttonHeight * 2 + sideActionGap)) / 2);

		this.editServerButton = Button.builder(Component.literal("Edit"), btn -> openEditPopup())
				.bounds(sideMargin, sideActionTopY, sideActionWidth, buttonHeight)
				.tooltip(Tooltip.create(Component.literal("Edit selected server")))
				.build();

		this.deleteServerButton = Button.builder(Component.literal("\uD83D\uDDD1"), btn -> deleteSelectedServer())
				.bounds(sideMargin, sideActionTopY + buttonHeight + sideActionGap, sideActionWidth, buttonHeight)
				.tooltip(Tooltip.create(Component.literal("Delete selected server")))
				.build();

		this.addRenderableWidget(titleScreenButton);
		this.addRenderableWidget(this.joinServerButton);
		this.addRenderableWidget(addServerButton);
		this.addRenderableWidget(refreshButton);
		this.addRenderableWidget(this.editServerButton);
		this.addRenderableWidget(this.deleteServerButton);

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
				new AddServerPopupScreen(this, current.name(), current.address(), this::updateSelectedServer)
		);
	}

	private void updateSelectedServer(String name, String token) {
		if (!hasValidSelection()) {
			return;
		}
		this.servers.set(this.selectedIndex, new ServerEntry(name, token));
		this.listVisible = true;
		updateSlotWidgets();
		updateActionStates();
	}

	private void deleteSelectedServer() {
		if (!hasValidSelection()) {
			return;
		}
		this.servers.remove(this.selectedIndex);
		if (this.servers.isEmpty()) {
			this.selectedIndex = -1;
		} else if (this.selectedIndex >= this.servers.size()) {
			this.selectedIndex = this.servers.size() - 1;
		}
		updateSlotWidgets();
		updateActionStates();
	}

	private void refreshServerList() {
		List<ServerEntry> reloaded = fetchServers();
		this.servers.clear();
		this.servers.addAll(reloaded);

		if (this.selectedIndex >= this.servers.size()) {
			this.selectedIndex = this.servers.isEmpty() ? -1 : 0;
		}

		this.listVisible = true;
		updateSlotWidgets();
		updateActionStates();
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
				slot.setMessage(Component.literal(prefix + entry.name() + "  [" + entry.address() + "]"));
				slot.visible = true;
				slot.active = true;
			}
		}
	}

	private void updateActionStates() {
		boolean hasSelection = hasValidSelection();
		this.joinServerButton.active = this.listVisible && hasSelection;
		this.editServerButton.active = this.listVisible && hasSelection;
		this.deleteServerButton.active = this.listVisible && hasSelection;
	}

	private boolean hasValidSelection() {
		return this.selectedIndex >= 0 && this.selectedIndex < this.servers.size();
	}

	private void addServerFromPopup(String name, String token) {
		if (this.servers.size() < MAX_VISIBLE_SLOTS) {
			this.servers.add(new ServerEntry(name, token));
		} else {
			this.servers.set(MAX_VISIBLE_SLOTS - 1, new ServerEntry(name, token));
		}

		this.selectedIndex = this.servers.size() - 1;
		this.listVisible = true;
		updateSlotWidgets();
		updateActionStates();
	}

	private List<ServerEntry> fetchServers() {
		// No presets: returns the current user-entered entries capped to 4 slots.
		// Swap this to read from your config/JSON file if you want persistence across restarts.
		if (this.servers.isEmpty()) {
			return List.of();
		}
		return List.copyOf(this.servers.subList(0, Math.min(this.servers.size(), MAX_VISIBLE_SLOTS)));
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(new TitleScreen());
	}

	private record ServerEntry(String name, String address) {}
}
