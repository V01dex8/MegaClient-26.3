package com.megaclient.mixin;

import com.megaclient.ModSettingsScreen;
import com.megaclient.ScreenHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addMegaClientMenuButton(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(
            Component.literal("§d★ Настройки MegaClient ★"),
            b -> ScreenHelper.open(this.minecraft, new ModSettingsScreen(this))
        ).bounds(this.width / 2 - 100, this.height / 4 + 22, 200, 20).build());
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void customRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xFF141124, 0xFF090710);
        graphics.centeredText(this.font, "§l§dMEGA CLIENT §f26.3", this.width / 2, this.height / 4 - 10, 0xFFFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ci.cancel();
    }
}
