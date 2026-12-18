package com.megaclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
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
        int centerX = this.width / 2 - 105;
        int startY = this.height / 4 - 5;

        this.addRenderableWidget(new NeonButton(centerX, startY, 210, 20,
            Component.literal("⚡ FPS Boost + Счётчик: " + (ClientConfig.fpsBoost ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.fpsBoost = !ClientConfig.fpsBoost;
                ClientConfig.applyFpsSettings();
                ClientConfig.save();
                btn.setMessage(Component.literal("⚡ FPS Boost + Счётчик: " + (ClientConfig.fpsBoost ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(centerX, startY + 25, 210, 20,
            Component.literal("🛡 Прочность брони и рук: " + (ClientConfig.armorHud ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.armorHud = !ClientConfig.armorHud;
                ClientConfig.save();
                btn.setMessage(Component.literal("🛡 Прочность брони и рук: " + (ClientConfig.armorHud ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(centerX, startY + 50, 210, 20,
            Component.literal("❤ ХП при наведении: " + (ClientConfig.showTargetHp ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.showTargetHp = !ClientConfig.showTargetHp;
                ClientConfig.save();
                btn.setMessage(Component.literal("❤ ХП при наведении: " + (ClientConfig.showTargetHp ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(centerX, startY + 75, 210, 20,
            Component.literal("✦ Трейл за игроком: " + (ClientConfig.enableTrail ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.enableTrail = !ClientConfig.enableTrail;
                ClientConfig.save();
                btn.setMessage(Component.literal("✦ Трейл за игроком: " + (ClientConfig.enableTrail ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(centerX, startY + 100, 210, 20,
            Component.literal("🎨 Цвет трейла: §d" + ClientConfig.getColorName()),
            btn -> {
                ClientConfig.nextColor();
                btn.setMessage(Component.literal("🎨 Цвет трейла: §d" + ClientConfig.getColorName()));
            }
        ));

        this.addRenderableWidget(new NeonButton(centerX, startY + 132, 210, 22,
            Component.literal("✔ Готово"),
            btn -> ScreenHelper.open(this.minecraft, this.parent)
        ));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        BackgroundRenderer.render(graphics, this.width, this.height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, "§l§dНАСТРОЙКИ §bMEGACLIENT", this.width / 2, 24, 0xFFFFFFFF);
    }
}
