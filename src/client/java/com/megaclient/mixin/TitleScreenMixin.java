package com.megaclient.mixin;

import com.megaclient.ModSettingsScreen;
import com.megaclient.NeonButton;
import com.megaclient.ScreenHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Unique private final float[][] stars = new float[65][4];
    @Unique private boolean starsInit = false;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void customInit(CallbackInfo ci) {
        if (!starsInit) {
            Random r = new Random();
            for (int i = 0; i < stars.length; i++) {
                stars[i][0] = r.nextFloat();
                stars[i][1] = r.nextFloat();
                stars[i][2] = 0.0008f + r.nextFloat() * 0.002f;
                stars[i][3] = 1 + r.nextInt(2);
            }
            starsInit = true;
        }

        int btnW = 190;
        int btnH = 24;
        int x = this.width / 2 - btnW / 2;
        int y = this.height / 2 - 42;

        this.addRenderableWidget(new NeonButton(x, y, btnW, btnH, Component.literal("▶ Одиночная игра"),
            b -> ScreenHelper.open(this.minecraft, new SelectWorldScreen(this))));
        this.addRenderableWidget(new NeonButton(x, y + 30, btnW, btnH, Component.literal("🌐 Сетевая игра"),
            b -> ScreenHelper.open(this.minecraft, new JoinMultiplayerScreen(this))));
        this.addRenderableWidget(new NeonButton(x, y + 60, btnW, btnH, Component.literal("✦ Настройки MegaClient"),
            b -> ScreenHelper.open(this.minecraft, new ModSettingsScreen(this))));
        this.addRenderableWidget(new NeonButton(x, y + 90, 92, btnH, Component.literal("⚙ Опции"),
            b -> ScreenHelper.open(this.minecraft, new OptionsScreen(this, this.minecraft.options))));
        this.addRenderableWidget(new NeonButton(x + 98, y + 90, 92, btnH, Component.literal("✖ Выход"),
            b -> this.minecraft.stop()));

        ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void customRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // Глубокий неоновый градиент
        graphics.fillGradient(0, 0, this.width, this.height, 0xFF0E0B1A, 0xFF1C1036);

        // Анимированные звёзды на фоне
        for (float[] star : stars) {
            star[1] -= star[2];
            if (star[1] < 0) star[1] = 1.0f;
            int sx = (int) (star[0] * this.width);
            int sy = (int) (star[1] * this.height);
            int size = (int) star[3];
            graphics.fill(sx, sy, sx + size, sy + size, 0x88B388FF);
        }

        // Центральная стеклянная подложка под меню
        int panelW = 220;
        int panelH = 195;
        int px = this.width / 2 - panelW / 2;
        int py = this.height / 2 - 80;
        graphics.fill(px, py, px + panelW, py + panelH, 0x880B0814);
        graphics.fill(px, py, px + panelW, py + 2, 0xFF9D00FF);

        // Заголовок и подпись
        graphics.centeredText(this.font, "§l§dMEGA §bCLIENT", this.width / 2, py + 14, 0xFFFFFFFF);
        graphics.centeredText(this.font, "§7Edition 26.3 • Custom Build", this.width / 2, py + 25, 0xFFAAAAAA);

        // Плашка профиля в левом верхнем углу
        String user = this.minecraft != null ? this.minecraft.getUser().getName() : "Player";
        graphics.fill(10, 10, 140, 32, 0x880B0814);
        graphics.fill(10, 10, 12, 32, 0xFF00E5FF);
        graphics.text(this.font, "§fИгрок: §b" + user, 18, 17, 0xFFFFFFFF);

        // Отрисовка кнопок
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ci.cancel();
    }
}
