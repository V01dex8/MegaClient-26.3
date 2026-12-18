package com.megaclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ModSettingsScreen extends Screen {
    private final Screen parent;

    public ModSettingsScreen(Screen parent) {
        super(Component.literal("Настройки MegaClient"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - 100;
        int startY = this.height / 4 + 20;

        this.addRenderableWidget(Button.builder(
            Component.literal("ХП при наведении: " + (ClientConfig.showTargetHp ? "ВКЛ" : "ВЫКЛ")),
            btn -> {
                ClientConfig.showTargetHp = !ClientConfig.showTargetHp;
                ClientConfig.save();
                btn.setMessage(Component.literal("ХП при наведении: " + (ClientConfig.showTargetHp ? "ВКЛ" : "ВЫКЛ")));
            }
        ).bounds(centerX, startY, 200, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Трейл за игроком: " + (ClientConfig.enableTrail ? "ВКЛ" : "ВЫКЛ")),
            btn -> {
                ClientConfig.enableTrail = !ClientConfig.enableTrail;
                ClientConfig.save();
                btn.setMessage(Component.literal("Трейл за игроком: " + (ClientConfig.enableTrail ? "ВКЛ" : "ВЫКЛ")));
            }
        ).bounds(centerX, startY + 28, 200, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Цвет трейла: " + ClientConfig.getColorName()),
            btn -> {
                ClientConfig.nextColor();
                btn.setMessage(Component.literal("Цвет трейла: " + ClientConfig.getColorName()));
            }
        ).bounds(centerX, startY + 56, 200, 20).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Готово"),
            btn -> ScreenHelper.open(this.minecraft, this.parent)
        ).bounds(centerX, startY + 95, 200, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xD0141124, 0xE0090710);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 30, 0xFFFFFFFF);
    }
}
