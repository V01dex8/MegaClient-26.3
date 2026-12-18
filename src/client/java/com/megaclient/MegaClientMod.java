package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public class MegaClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CROSSHAIR,
            Identifier.fromNamespaceAndPath("megaclient", "hud_overlay"),
            (graphics, tickCounter) -> {
                Minecraft mc = Minecraft.getInstance();
                int currentY = 8;

                // 1. Счётчик FPS
                if (ClientConfig.fpsBoost) {
                    int fps = mc.getFps();
                    String fpsText = "§b⚡ FPS: §f" + fps;
                    int boxW = mc.font.width(fpsText) + 14;
                    graphics.fill(8, currentY, 8 + boxW, currentY + 16, 0x900E0B1A);
                    graphics.fill(8, currentY, 10, currentY + 16, 0xFF00E5FF);
                    graphics.text(mc.font, fpsText, 14, currentY + 4, 0xFFFFFFFF);
                    currentY += 20;
                }

                // 2. Прочность брони и предметов в руках
                if (ClientConfig.armorHud && mc.player != null) {
                    EquipmentSlot[] slots = {
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET,
                        EquipmentSlot.MAINHAND,
                        EquipmentSlot.OFFHAND
                    };
                    String[] names = {"Шлем", "Грудь", "Штаны", "Боты", "Рука", "2-я рука"};

                    for (int i = 0; i < slots.length; i++) {
                        ItemStack stack = mc.player.getItemBySlot(slots[i]);
                        if (stack.isEmpty()) continue;

                        if (stack.isDamageableItem()) {
                            int max = stack.getMaxDamage();
                            int rem = max - stack.getDamageValue();
                            float ratio = Math.max(0f, Math.min(1f, (float) rem / max));

                            String colorCode = ratio > 0.6f ? "§a" : (ratio > 0.3f ? "§e" : "§c");
                            int barColor = ratio > 0.6f ? 0xFF00E676 : (ratio > 0.3f ? 0xFFFFD600 : 0xFFFF1744);

                            String line = "§7" + names[i] + ": " + colorCode + rem + "§7/" + max;
                            int w = Math.max(92, mc.font.width(line) + 12);

                            graphics.fill(8, currentY, 8 + w, currentY + 15, 0x900E0B1A);
                            graphics.fill(8, currentY, 10, currentY + 15, 0xFF9D00FF);
                            graphics.text(mc.font, line, 14, currentY + 3, 0xFFFFFFFF);

                            // Полоска прочности снизу карточки
                            int barWidth = (int) ((w - 4) * ratio);
                            graphics.fill(10, currentY + 13, 10 + barWidth, currentY + 15, barColor);
                            currentY += 17;
                        } else if (slots[i] == EquipmentSlot.MAINHAND || slots[i] == EquipmentSlot.OFFHAND) {
                            String itemName = stack.getHoverName().getString();
                            if (itemName.length() > 14) itemName = itemName.substring(0, 14) + "..";
                            String line = "§7" + names[i] + ": §f" + itemName + (stack.getCount() > 1 ? " §bx" + stack.getCount() : "");
                            int w = Math.max(92, mc.font.width(line) + 12);

                            graphics.fill(8, currentY, 8 + w, currentY + 14, 0x900E0B1A);
                            graphics.fill(8, currentY, 10, currentY + 14, 0xFF9D00FF);
                            graphics.text(mc.font, line, 14, currentY + 3, 0xFFFFFFFF);
                            currentY += 16;
                        }
                    }
                }

                // 3. ХП цели под прицелом
                if (ClientConfig.showTargetHp && mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target) {
                    String hpText = String.format("§c❤ §f%.1f / %.1f", target.getHealth(), target.getMaxHealth());
                    int x = mc.getWindow().getGuiScaledWidth() / 2;
                    int y = mc.getWindow().getGuiScaledHeight() / 2 + 12;
                    graphics.centeredText(mc.font, hpText, x, y, 0xFFFFFFFF);
                }
            }
        );
    }
}
