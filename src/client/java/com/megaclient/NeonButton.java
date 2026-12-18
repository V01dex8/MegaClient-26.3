package com.megaclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class NeonButton extends Button {
    private float hoverAnim = 0f;

    public NeonButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean hovered = this.isHoveredOrFocused();
        hoverAnim += ((hovered ? 1f : 0f) - hoverAnim) * 0.25f;

        int bgAlpha = (int) (150 + hoverAnim * 65);
        int bgColor = (bgAlpha << 24) | 0x161228;
        int borderColor = hovered ? 0xFF00E5FF : 0xFF8A2BE2;

        // Полупрозрачный фон кнопки
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bgColor);

        // Неоновая рамка по краям
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + 1, borderColor);
        graphics.fill(this.getX(), this.getY() + this.getHeight() - 1, this.getX() + this.getWidth(), this.getY() + this.getHeight(), borderColor);
        graphics.fill(this.getX(), this.getY(), this.getX() + 2, this.getY() + this.getHeight(), borderColor);
        graphics.fill(this.getX() + this.getWidth() - 1, this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), borderColor);

        // Текст по центру
        int textColor = hovered ? 0xFFFFFFFF : 0xFFE0D7FF;
        Minecraft mc = Minecraft.getInstance();
        graphics.centeredText(mc.font, this.getMessage(), this.getX() + this.getWidth() / 2, this.getY() + (this.getHeight() - 8) / 2, textColor);
    }
}
