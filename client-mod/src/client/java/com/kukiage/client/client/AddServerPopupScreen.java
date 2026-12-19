package com.kukiage.client.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;

public class AddServerPopupScreen extends Screen {
    private final Screen parent;
    private final String initialName;
    private final String initialToken;
    private final BiConsumer<String, String> onConfirm;
    private EditBox nameBox;
    private EditBox tokenBox;
    private Button confirmButton;

    public AddServerPopupScreen(Screen parent, String initialName, String initialToken, BiConsumer<String, String> onConfirm) {
        super(Component.literal(initialToken == null ? "Add Server" : "Edit Server"));
        this.parent = parent;
        this.initialName = initialName;
        this.initialToken = initialToken;
        this.onConfirm = onConfirm;
    }

    @Override
    protected void init() {

        int boxWidth = 220;
        int boxHeight = 20;
        int centerX = this.width / 2;
        int panelTop = (this.height - 164) / 2;

        // Optional server name field
        this.nameBox = new EditBox(this.font, centerX - boxWidth / 2, panelTop + 42, boxWidth, boxHeight, Component.literal("Server Name"));
        this.nameBox.setMaxLength(32);
        this.nameBox.setHint(Component.literal("Server Name (optional)"));

        // Primary input: Server Token (like Direct Connect's address field)
        this.tokenBox = new EditBox(this.font, centerX - boxWidth / 2, panelTop + 78, boxWidth, boxHeight, Component.literal("Server Token"));
        this.tokenBox.setMaxLength(128);
        this.tokenBox.setHint(Component.literal("Server Token"));
        this.tokenBox.setResponder(text -> updateConfirmState());

        if (this.initialName != null) {
            this.nameBox.setValue(this.initialName);
        }
        if (this.initialToken != null) {
            this.tokenBox.setValue(this.initialToken);
        }

        int buttonWidth = 105;
        int buttonGap = 10;
        int buttonY = panelTop + 120;

        this.confirmButton = Button.builder(Component.literal(this.initialToken == null ? "Add Server" : "Save"), btn -> submit())
                .bounds(centerX - buttonWidth - buttonGap / 2, buttonY, buttonWidth, 20)
                .build();

        Button cancelButton = Button.builder(Component.literal("Cancel"), btn -> onClose())
                .bounds(centerX + buttonGap / 2, buttonY, buttonWidth, 20)
                .build();

        this.addRenderableWidget(this.nameBox);
        this.addRenderableWidget(this.tokenBox);
        this.addRenderableWidget(this.confirmButton);
        this.addRenderableWidget(cancelButton);

        this.setInitialFocus(this.tokenBox);
        updateConfirmState();
    }

    private void submit() {
        String token = this.tokenBox.getValue().trim();
        if (token.isEmpty()) {
            return;
        }
        String rawName = this.nameBox.getValue().trim();
        String name = rawName.isEmpty() ? "Server" : rawName;

        this.onConfirm.accept(name, token);
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    private void updateConfirmState() {
        if (this.confirmButton != null && this.tokenBox != null) {
            this.confirmButton.active = !this.tokenBox.getValue().trim().isEmpty();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // Dimmed backdrop + centered dialog card
        int panelWidth = 256;
        int panelHeight = 164;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(0, 0, this.width, this.height, 0x90000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xE6181818);
        graphics.fill(left, top, left + panelWidth, top + 1, 0xFF707070);
        graphics.fill(left, top + panelHeight - 1, left + panelWidth, top + panelHeight, 0xFF707070);
        graphics.fill(left, top, left + 1, top + panelHeight, 0xFF707070);
        graphics.fill(left + panelWidth - 1, top, left + panelWidth, top + panelHeight, 0xFF707070);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(this.font, this.title, this.width / 2, top + 10, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("Name"), left + 18, this.nameBox.getY() - 11, 0xFFA0A0A0, false);
        graphics.text(this.font, Component.literal("Server Token"), left + 18, this.tokenBox.getY() - 11, 0xFFA0A0A0, false);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }
}
