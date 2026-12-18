package com.megaclient.mixin;

import com.megaclient.BackgroundRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
    @Unique private static Field progressField;
    @Unique private static boolean fieldChecked = false;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderCustomLoadingScreen(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;

        if (!fieldChecked) {
            for (Field f : LoadingOverlay.class.getDeclaredFields()) {
                if (f.getType() == float.class) {
                    f.setAccessible(true);
                    progressField = f;
                    break;
                }
            }
            fieldChecked = true;
        }

        float progress = 0.5f;
        try {
            if (progressField != null) {
                progress = Math.max(0f, Math.min(1f, progressField.getFloat(this)));
            }
        } catch (Exception ignored) {}

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        graphics.nextStratum();

        // Фирменный тёмно-фиолетовый фон со звёздами
        BackgroundRenderer.render(graphics, width, height);

        // Центральный логотип
        int centerX = width / 2;
        int centerY = height / 2;
        graphics.centeredText(mc.font, "§l§dMEGA §bCLIENT", centerX, centerY - 28, 0xFFFFFFFF);
        graphics.centeredText(mc.font, "§7Загрузка ресурсов • Edition 26.3", centerX, centerY - 14, 0xFFAAAAAA);

        // Неоновая полоса прогресса
        int barW = 200;
        int barH = 8;
        int barX = centerX - barW / 2;
        int barY = centerY + 10;

        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF8A2BE2);
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF0B0814);

        int fillW = (int) (barW * progress);
        if (fillW > 0) {
            graphics.fill(barX, barY, barX + fillW, barY + barH, 0xFF00E5FF);
        }

        int percent = (int) (progress * 100);
        graphics.centeredText(mc.font, "§b" + percent + "%", centerX, barY + 14, 0xFFFFFFFF);
    }
}
