package com.megaclient.mixin;

import com.megaclient.ClientConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderTargetHp(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!ClientConfig.showTargetHp) return;
        if (this.minecraft.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
            String hpText = String.format("§c❤ §f%.1f / %.1f", target.getHealth(), target.getMaxHealth());
            int x = this.minecraft.getWindow().getGuiScaledWidth() / 2;
            int y = this.minecraft.getWindow().getGuiScaledHeight() / 2 + 12;
            graphics.centeredText(this.minecraft.font, hpText, x, y, 0xFFFFFFFF);
        }
    }
}
