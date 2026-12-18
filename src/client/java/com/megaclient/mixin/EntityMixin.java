package com.megaclient.mixin;

import com.megaclient.ClientConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "shouldRenderAtSqrDistance", at = @At("HEAD"), cancellable = true, require = 0)
    private void cullDistantEntities(double distanceSqr, CallbackInfoReturnable<Boolean> cir) {
        if (ClientConfig.fpsBoost && !(((Object) this) instanceof Player)) {
            if (distanceSqr > 1024.0) { // Не рендерить мобов и предметы дальше 32 блоков
                cir.setReturnValue(false);
            }
        }
    }
}
