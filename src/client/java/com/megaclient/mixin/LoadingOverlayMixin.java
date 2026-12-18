package com.megaclient.mixin;

import com.megaclient.BackgroundRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
    @Shadow @Final private Minecraft minecraft;

    @Unique private static Field progressField;
    @Unique private static Field fadeOutField;
    @Unique private static boolean fieldsChecked = false;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderCustomLoadingScreen(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.minecraft == null) return;

        if (!fieldsChecked) {
            for (Field f : LoadingOverlay.class.getDeclaredFields()) {
                if (f.getType() == float.class) {
                    f.setAccessible(true);
                    progressField = f;
                } else if (f.getType() == long.class && fadeOutField == null) {
                    // Ищем поле fadeOutStart (обычно второе long поле после fadeInStart)
                    f.setAccessible(true);
                }
            }
            longFieldsCheck();
            fieldsChecked = true;
        }

        float progress = 0.5f;
        boolean isFadingOut = false;

        try {
            if (progressField != null) {
                progress = Math.max(0f, Math.min(1f, progressField.getFloat(this)));
            }
            if (fadeOutField != null) {
                long fadeOutVal = fadeOutField.getLong(this);
                if (fadeOutVal > 0L) {
                    isFadingOut = true;
                }
            }
        } catch (Exception ignored) {}

        // Во время плавного исчезновения перед главным меню не перекрываем экран
        if (isFadingOut) return;

        int width = this.minecraft.getWindow().getGuiScaledWidth();
        int height = this.minecraft.getWindow().getGuiScaledHeight();

        // Фирменный тёмно-фиолетовый фон со звёздами
        BackgroundRenderer.render(graphics, width, height);

        // Центральный логотип
        int centerX = width / 2;
        int centerY = height / 2;
        graphics.centeredText(this.minecraft.font, "§l§dMEGA §bCLIENT", centerX, centerY - 28, 0xFFFFFFFF);
        graphics.centeredText(this.minecraft.font, "§7Загрузка ресурсов • Edition 26.3", centerX, centerY - 14, 0xFFAAAAAA);

        // Полоса загрузки
        int barW = 200;
        int barH = 8;
        int barX = centerX - barW / 2;
        int barY = centerY + 10;

        // Подложка и рамка бара
        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF8A2BE2);
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF0B0814);

        // Заполнение прогресса
        int fillW = (int) (barW * progress);
        if (fillW > 0) {
            graphics.fill(barX, barY, barX + fillW, barY + barH, 0xFF00E5FF);
        }

        int percent = (int) (progress * 100);
        graphics.centeredText(this.minecraft.font, "§b" + percent + "%", centerX, barY + 14, 0xFFFFFFFF);
    }

    @Unique
    private static void longFieldsCheck() {
        int count = 0;
        for (Field f : LoadingOverlay.class.getDeclaredFields()) {
            if (f.getType() == long.class) {
                f.setAccessible(true);
                count++;
                if (count == 2) {
                    fadeOutField = f;
                    break;
                }
            }
        }
    }
}
