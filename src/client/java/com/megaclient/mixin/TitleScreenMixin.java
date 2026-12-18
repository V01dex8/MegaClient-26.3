package com.megaclient.mixin;

import com.megaclient.ScreenHelper;

import com.megaclient.ModSettingsScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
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

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void customInit(CallbackInfo ci) {
        int btnWidth = 180;
        int btnHeight = 22;
        int x = this.width / 2 - btnWidth / 2;
        int y = this.height / 2 - 30;

        this.addRenderableWidget(Button.builder(Component.literal("Одиночная игра"), b -> ScreenHelper.open(this.minecraft, new SelectWorldScreen(this))).bounds(x, y, btnWidth, btnHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("Сетевая игра"), b -> ScreenHelper.open(this.minecraft, new JoinMultiplayerScreen(this))).bounds(x, y + 26, btnWidth, btnHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("Настройки"), b -> ScreenHelper.open(this.minecraft, new OptionsScreen(this, this.minecraft.options))).bounds(x, y + 52, btnWidth, btnHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("§dНастройки MegaClient"), b -> ScreenHelper.open(this.minecraft, new ModSettingsScreen(this))).bounds(x, y + 78, btnWidth, btnHeight).build());
        this.addRenderableWidget(Button.builder(Component.literal("Выйти из игры"), b -> this.minecraft.stop()).bounds(x, y + 104, btnWidth, btnHeight).build());

        ci.cancel();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void customRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xFF141124, 0xFF090710);
        graphics.centeredText(this.font, "§l§dMEGA CLIENT §f26.3", this.width / 2, this.height / 2 - 70, 0xFFFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ci.cancel();
    }
}
