package com.david.nuclear;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class FatManScreen extends HandledScreen<FatManScreenHandler> {
    public FatManScreen(FatManScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.addDrawableChild(ButtonWidget.builder(Text.literal("АКТИВИРОВАТЬ"), button -> {
            if (this.client != null && this.client.interactionManager != null) {
                this.client.interactionManager.clickButton(this.handler.syncId, 0);
            }
        }).dimensions(this.x + 43, this.y + 52, 90, 20).build());
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(this.x, this.y, this.x + this.backgroundWidth, this.y + this.backgroundHeight, 0xE0202020);
        context.drawBorder(this.x, this.y, this.backgroundWidth, this.backgroundHeight, 0xFFFFAA00);
        context.fill(this.x + 79, this.y + 25, this.x + 97, this.y + 43, 0xFF555555);
        context.drawBorder(this.x + 79, this.y + 25, 18, 18, 0xFFFF5555);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, "Топливо (ПКМ по слоту):", this.x + 88, this.y + 14, 0xFFCCCCCC);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}

