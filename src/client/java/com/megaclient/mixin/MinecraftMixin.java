package com.megaclient.mixin;

import com.megaclient.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Nullable public LocalPlayer player;
    @Shadow @Nullable public ClientLevel level;

    @Inject(method = "tick", at = @At("TAIL"))
    private void spawnTrail(CallbackInfo ci) {
        if (!ClientConfig.enableTrail || this.player == null || this.level == null) return;
        if (this.player.getDeltaMovement().horizontalDistanceSqr() > 0.0002) {
            int hex = ClientConfig.getTrailColor();
            DustParticleOptions megaDust = new DustParticleOptions(hex, 3.5f);
            DustParticleOptions largeDust = new DustParticleOptions(hex, 2.5f);

            for (int i = 0; i < 15; i++) {
                double ox = (Math.random() - 0.5) * 0.75;
                double oy = Math.random() * 1.4;
                double oz = (Math.random() - 0.5) * 0.75;
                this.level.addParticle(i % 2 == 0 ? megaDust : largeDust,
                    this.player.getX() + ox,
                    this.player.getY() + 0.1 + oy,
                    this.player.getZ() + oz,
                    0, 0.02, 0);
            }
        }
    }
}
