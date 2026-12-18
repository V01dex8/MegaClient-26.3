package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public class MegaClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CROSSHAIR,
            Identifier.fromNamespaceAndPath("megaclient", "hud_overlay"),
            (graphics, tickCounter) -> {
                Minecraft mc = Minecraft.getInstance();

                // Счётчик FPS в левом верхнем углу
                if (ClientConfig.fpsBoost) {
                    int fps = mc.getFps();
                    String fpsText = "§b⚡ FPS: §f" + fps;
                    int boxW = mc.font.width(fpsText) + 14;
                    graphics.fill(8, 8, 8 + boxW, 24, 0x900E0B1A);
                    graphics.fill(8, 8, 10, 24, 0xFF00E5FF);
                    graphics.text(mc.font, fpsText, 14, 12, 0xFFFFFFFF);
                }

                // ХП цели под прицелом
                if (ClientConfig.showTargetHp && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                    String hpText = String.format("§c❤ §f%.1f / %.1f", target.getHealth(), target.getMaxHealth());
                    int x = mc.getWindow().getGuiScaledWidth() / 2;
                    int y = mc.getWindow().getGuiScaledHeight() / 2 + 12;
                    graphics.centeredText(mc.font, hpText, x, y, 0xFFFFFFFF);
                }
            }
        );
    }
}
