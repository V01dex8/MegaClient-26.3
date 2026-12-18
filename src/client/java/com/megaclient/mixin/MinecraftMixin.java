package com.megaclient.mixin;

import com.megaclient.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Nullable public LocalPlayer player;
    @Shadow @Nullable public ClientLevel level;

    @Unique private Vec3 lastTrailPos = null;

    @Inject(method = "tick", at = @At("TAIL"))
    private void spawnRibbonTrail(CallbackInfo ci) {
        if (!ClientConfig.enableTrail || this.player == null || this.level == null) {
            this.lastTrailPos = null;
            return;
        }

        Vec3 currentPos = this.player.position();
        if (this.lastTrailPos != null && this.lastTrailPos.distanceToSqr(currentPos) > 0.0005 && this.lastTrailPos.distanceToSqr(currentPos) < 25.0) {
            int hex = ClientConfig.getTrailColor();
            DustParticleOptions coreDust = new DustParticleOptions(hex, 3.8f);

            int steps = 12;
            for (int s = 0; s <= steps; s++) {
                double t = (double) s / steps;
                double x = this.lastTrailPos.x + (currentPos.x - this.lastTrailPos.x) * t;
                double y = this.lastTrailPos.y + (currentPos.y - this.lastTrailPos.y) * t;
                double z = this.lastTrailPos.z + (currentPos.z - this.lastTrailPos.z) * t;

                for (double h = 0.15; h <= 1.35; h += 0.3) {
                    this.level.addParticle(coreDust, x, y + h, z, 0, 0, 0);
                }
            }
        }
        this.lastTrailPos = currentPos;
    }
}
