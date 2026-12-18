package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.joml.Vector3f;

public class MegaClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            if (!ClientConfig.showTargetHp) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                String hpText = String.format("§c❤ §f%.1f / %.1f", target.getHealth(), target.getMaxHealth());
                int x = mc.getWindow().getGuiScaledWidth() / 2;
                int y = mc.getWindow().getGuiScaledHeight() / 2 + 12;
                graphics.drawCenteredString(mc.font, hpText, x, y, 0xFFFFFF);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!ClientConfig.enableTrail || mc.player == null || mc.level == null) return;
            if (mc.player.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
                int hex = ClientConfig.getTrailColor();
                float r = ((hex >> 16) & 0xFF) / 255f;
                float g = ((hex >> 8) & 0xFF) / 255f;
                float b = (hex & 0xFF) / 255f;
                DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.2f);
                mc.level.addParticle(dust, mc.player.getX(), mc.player.getY() + 0.15, mc.player.getZ(), 0, 0, 0);
            }
        });
    }
}
