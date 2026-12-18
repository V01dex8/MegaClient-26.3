package com.megaclient.mixin;

import com.megaclient.ModSettingsScreen;
import com.megaclient.NeonButton;
import com.megaclient.ScreenHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addMegaClientButton(CallbackInfo ci) {
        this.addRenderableWidget(new NeonButton(
            this.width / 2 - 75, 8, 150, 20,
            Component.literal("✦ MegaClient..."),
            btn -> ScreenHelper.open(this.minecraft, new ModSettingsScreen(this))
        ));
    }
}
