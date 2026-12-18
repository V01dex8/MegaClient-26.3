package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public class MegaClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CROSSHAIR,
            Identifier.fromNamespaceAndPath("megaclient", "target_hp"),
            (graphics, tickCounter) -> {
                if (!ClientConfig.showTargetHp) return;
                Minecraft mc = Minecraft.getInstance();
                if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                    String hpText = String.format("§c❤ §f%.1f / %.1f", target.getHealth(), target.getMaxHealth());
                    int x = mc.getWindow().getGuiScaledWidth() / 2;
                    int y = mc.getWindow().getGuiScaledHeight() / 2 + 12;
                    graphics.centeredText(mc.font, hpText, x, y, 0xFFFFFFFF);
                }
            }
        );

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!ClientConfig.enableTrail || mc.player == null || mc.level == null) return;
            if (mc.player.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
                int hex = ClientConfig.getTrailColor();
                DustParticleOptions dust = new DustParticleOptions(hex, 1.2f);
                mc.level.addParticle(dust, mc.player.getX(), mc.player.getY() + 0.15, mc.player.getZ(), 0, 0, 0);
            }
        });
    }
}
