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
        int colW = 165;
        int gap = 10;
        int leftX = this.width / 2 - colW - gap / 2;
        int rightX = this.width / 2 + gap / 2;
        int startY = this.height / 4 - 20;

        // Левая колонка
        this.addRenderableWidget(new NeonButton(leftX, startY, colW, 20,
            Component.literal("⚡ FPS Boost: " + (ClientConfig.fpsBoost ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.fpsBoost = !ClientConfig.fpsBoost;
                ClientConfig.applyFpsSettings();
                ClientConfig.save();
                btn.setMessage(Component.literal("⚡ FPS Boost: " + (ClientConfig.fpsBoost ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(leftX, startY + 23, colW, 20,
            Component.literal("🛡 Броня и руки: " + (ClientConfig.armorHud ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.armorHud = !ClientConfig.armorHud;
                ClientConfig.save();
                btn.setMessage(Component.literal("🛡 Броня и руки: " + (ClientConfig.armorHud ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(leftX, startY + 46, colW, 20,
            Component.literal("🧭 Координаты: " + (ClientConfig.coordsHud ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.coordsHud = !ClientConfig.coordsHud;
                ClientConfig.save();
                btn.setMessage(Component.literal("🧭 Координаты: " + (ClientConfig.coordsHud ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(leftX, startY + 69, colW, 20,
            Component.literal("⛏ ore_cords: " + (ClientConfig.oreCords ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.oreCords = !ClientConfig.oreCords;
                ClientConfig.save();
                btn.setMessage(Component.literal("⛏ ore_cords: " + (ClientConfig.oreCords ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(leftX, startY + 92, colW, 20,
            Component.literal("⌨ Keystrokes: " + (ClientConfig.keystrokes ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.keystrokes = !ClientConfig.keystrokes;
                ClientConfig.save();
                btn.setMessage(Component.literal("⌨ Keystrokes: " + (ClientConfig.keystrokes ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(leftX, startY + 115, colW, 20,
            Component.literal("🍗 Насыщение: " + (ClientConfig.saturationHud ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.saturationHud = !ClientConfig.saturationHud;
                ClientConfig.save();
                btn.setMessage(Component.literal("🍗 Насыщение: " + (ClientConfig.saturationHud ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        // Правая колонка
        this.addRenderableWidget(new NeonButton(rightX, startY, colW, 20,
            Component.literal("☀ Fullbright: " + (ClientConfig.fullbright ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.fullbright = !ClientConfig.fullbright;
                ClientConfig.save();
                btn.setMessage(Component.literal("☀ Fullbright: " + (ClientConfig.fullbright ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(rightX, startY + 23, colW, 20,
            Component.literal("❤ ХП цели: " + (ClientConfig.showTargetHp ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.showTargetHp = !ClientConfig.showTargetHp;
                ClientConfig.save();
                btn.setMessage(Component.literal("❤ ХП цели: " + (ClientConfig.showTargetHp ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(rightX, startY + 46, colW, 20,
            Component.literal("✦ Трейл: " + (ClientConfig.enableTrail ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.enableTrail = !ClientConfig.enableTrail;
                ClientConfig.save();
                btn.setMessage(Component.literal("✦ Трейл: " + (ClientConfig.enableTrail ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(rightX, startY + 69, colW, 20,
            Component.literal("😇 Нимб: " + (ClientConfig.enableHalo ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.enableHalo = !ClientConfig.enableHalo;
                ClientConfig.save();
                btn.setMessage(Component.literal("😇 Нимб: " + (ClientConfig.enableHalo ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(rightX, startY + 92, colW, 20,
            Component.literal("💥 Искры удара: " + (ClientConfig.hitParticles ? "§aВКЛ" : "§cВЫКЛ")),
            btn -> {
                ClientConfig.hitParticles = !ClientConfig.hitParticles;
                ClientConfig.save();
                btn.setMessage(Component.literal("💥 Искры удара: " + (ClientConfig.hitParticles ? "§aВКЛ" : "§cВЫКЛ")));
            }
        ));

        this.addRenderableWidget(new NeonButton(rightX, startY + 115, colW, 20,
            Component.literal("🎨 Цвет: §d" + ClientConfig.getColorName()),
            btn -> {
                ClientConfig.nextColor();
                btn.setMessage(Component.literal("🎨 Цвет: §d" + ClientConfig.getColorName()));
            }
        ));

        // Кнопка сохранения снизу по центру
        this.addRenderableWidget(new NeonButton(this.width / 2 - 105, startY + 142, 210, 22,
            Component.literal("✔ Сохранить и выйти"),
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
        graphics.centeredText(this.font, "§l§dНАСТРОЙКИ §bMEGACLIENT", this.width / 2, 20, 0xFFFFFFFF);
    }
}
