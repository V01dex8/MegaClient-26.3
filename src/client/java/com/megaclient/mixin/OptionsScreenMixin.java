package com.megaclient.mixin;

import com.megaclient.ScreenHelper;

import com.megaclient.ModSettingsScreen;
import net.minecraft.client.gui.components.Button;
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
        this.addRenderableWidget(Button.builder(
            Component.literal("§dMegaClient..."),
            btn -> ScreenHelper.open(this.minecraft, new ModSettingsScreen(this))
        ).bounds(this.width / 2 - 75, 10, 150, 20).build());
    }
}
