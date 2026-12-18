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

    @Unique
    private static final String[] LOGO = {
        "X   X XXXXX  GGG   XXX ",
        "XX XX X     G     X   X",
        "X X X XXXX  G  GG XXXXX",
        "X   X X     G   G X   X",
        "X   X XXXXX  GGG  X   X"
    };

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

        int centerX = width / 2;
        int centerY = height / 2;

        // Пиксельный неоновый логотип MEGA (не зависит от шрифтов)
        int pixelSize = 4;
        int logoW = LOGO[0].length() * pixelSize;
        int logoStartX = centerX - logoW / 2;
        int logoStartY = centerY - 38;

        for (int row = 0; row < LOGO.length; row++) {
            String line = LOGO[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) != ' ') {
                    int color = col < 12 ? 0xFFD500F9 : 0xFF00E5FF;
                    int px = logoStartX + col * pixelSize;
                    int py = logoStartY + row * pixelSize;
                    graphics.fill(px, py, px + pixelSize - 1, py + pixelSize - 1, color);
                }
            }
        }

        // Неоновая полоса прогресса
        int barW = 210;
        int barH = 8;
        int barX = centerX - barW / 2;
        int barY = centerY + 6;

        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF8A2BE2);
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF0B0814);

        int fillW = (int) (barW * progress);
        if (fillW > 0) {
            graphics.fill(barX, barY, barX + fillW, barY + barH, 0xFF00E5FF);
        }
    }
}
