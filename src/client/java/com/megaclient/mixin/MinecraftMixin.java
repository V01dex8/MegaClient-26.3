package com.megaclient.mixin;

import com.megaclient.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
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
    @Unique private boolean settingsApplied = false;
    @Unique private boolean appliedNightVision = false;
    @Unique private boolean wasAttacking = false;

    @Inject(method = "tick", at = @At("TAIL"))
    private void onClientTick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;

        if (!this.settingsApplied && mc.options != null) {
            ClientConfig.applyFpsSettings();
            this.settingsApplied = true;
        }

        if (this.player == null || this.level == null) {
            this.lastTrailPos = null;
            return;
        }

        // Fullbright
        if (ClientConfig.fullbright) {
            MobEffectInstance current = this.player.getEffect(MobEffects.NIGHT_VISION);
            if (current == null || current.getDuration() < 260) {
                this.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
                this.appliedNightVision = true;
            }
        } else if (this.appliedNightVision) {
            this.player.removeEffect(MobEffects.NIGHT_VISION);
            this.appliedNightVision = false;
        }

        int hex = ClientConfig.getTrailColor();

        // 1. Неоновый нимб над головой (от 3-го лица)
        if (ClientConfig.enableHalo && !mc.options.getCameraType().isFirstPerson()) {
            DustParticleOptions haloDust = new DustParticleOptions(hex, 1.0f);
            double haloY = this.player.getY() + this.player.getBbHeight() + 0.35;
            double radius = 0.42;
            double spin = (System.currentTimeMillis() % 2000L) / 2000.0 * Math.PI * 2.0;
            int points = 12;
            for (int i = 0; i < points; i++) {
                double angle = spin + (Math.PI * 2.0 * i / points);
                double hx = this.player.getX() + Math.cos(angle) * radius;
                double hz = this.player.getZ() + Math.sin(angle) * radius;
                this.level.addParticle(haloDust, hx, haloY, hz, 0, 0, 0);
            }
        }

        // 2. Искры при ударе по сущности
        boolean attackingNow = mc.options != null && mc.options.keyAttack.isDown();
        if (ClientConfig.hitParticles && attackingNow && !this.wasAttacking && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
            DustParticleOptions sparkDust = new DustParticleOptions(hex, 1.7f);
            double tx = target.getX();
            double ty = target.getY() + target.getBbHeight() * 0.55;
            double tz = target.getZ();
            for (int i = 0; i < 20; i++) {
                double vx = (Math.random() - 0.5) * 0.45;
                double vy = (Math.random() - 0.2) * 0.45;
                double vz = (Math.random() - 0.5) * 0.45;
                this.level.addParticle(sparkDust, tx, ty, tz, vx, vy, vz);
            }
        }
        this.wasAttacking = attackingNow;

        // 3. Трейл за игроком
        if (!ClientConfig.enableTrail) {
            this.lastTrailPos = null;
            return;
        }

        Vec3 look = this.player.getLookAngle();
        Vec3 backOffset = new Vec3(-look.x, 0, -look.z).normalize().scale(mc.options.getCameraType().isFirstPerson() ? 0.85 : 0.35);
        Vec3 currentPos = this.player.position().add(backOffset);

        if (this.lastTrailPos != null && this.lastTrailPos.distanceToSqr(currentPos) > 0.001 && this.lastTrailPos.distanceToSqr(currentPos) < 25.0) {
            DustParticleOptions coreDust = new DustParticleOptions(hex, 1.5f);
            int steps = ClientConfig.fpsBoost ? 5 : 8;
            for (int s = 0; s <= steps; s++) {
                double t = (double) s / steps;
                double x = this.lastTrailPos.x + (currentPos.x - this.lastTrailPos.x) * t;
                double y = this.lastTrailPos.y + (currentPos.y - this.lastTrailPos.y) * t;
                double z = this.lastTrailPos.z + (currentPos.z - this.lastTrailPos.z) * t;

                for (double h = 0.15; h <= 0.75; h += 0.3) {
                    this.level.addParticle(coreDust, x, y + h, z, 0, -0.02, 0);
                }
            }
        }
        this.lastTrailPos = currentPos;
    }
}
