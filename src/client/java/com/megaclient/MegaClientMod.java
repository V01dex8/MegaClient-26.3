package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public class MegaClientMod implements ClientModInitializer {
    private static String getDirectionLetter(float yaw) {
        float rot = Mth.wrapDegrees(yaw);
        if (rot >= -45 && rot < 45) return "S";
        if (rot >= 45 && rot < 135) return "W";
        if (rot >= -135 && rot < -45) return "E";
        return "N";
    }

    private static ItemStack[] getOreIconsForHeight(int y, String dim) {
        if (dim.contains("the_end")) {
            return new ItemStack[0];
        }
        if (dim.contains("the_nether")) {
            if (y >= 8 && y <= 22) {
                return new ItemStack[]{new ItemStack(Items.ANCIENT_DEBRIS), new ItemStack(Items.GOLD_NUGGET), new ItemStack(Items.QUARTZ)};
            }
            return new ItemStack[]{new ItemStack(Items.QUARTZ), new ItemStack(Items.GOLD_NUGGET)};
        }
        if (y <= -54) {
            return new ItemStack[]{new ItemStack(Items.DIAMOND), new ItemStack(Items.REDSTONE)};
        }
        if (y <= -16) {
            return new ItemStack[]{new ItemStack(Items.DIAMOND), new ItemStack(Items.REDSTONE), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.LAPIS_LAZULI)};
        }
        if (y <= 16) {
            return new ItemStack[]{new ItemStack(Items.IRON_INGOT), new ItemStack(Items.LAPIS_LAZULI), new ItemStack(Items.GOLD_INGOT)};
        }
        if (y <= 48) {
            return new ItemStack[]{new ItemStack(Items.COPPER_INGOT), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.COAL)};
        }
        return new ItemStack[]{new ItemStack(Items.COAL), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.EMERALD)};
    }

    private static void drawKeyBox(GuiGraphicsExtractor graphics, Minecraft mc, int x, int y, int w, int h, String label, boolean pressed) {
        int bgColor = pressed ? 0xCC7B1FA2 : 0x900E0B1A;
        int borderColor = pressed ? 0xFF00E5FF : 0x889D00FF;
        int textColor = pressed ? 0xFFFFFFFF : 0xFFD0C4FF;

        graphics.fill(x, y, x + w, y + h, bgColor);
        graphics.fill(x, y, x + w, y + 1, borderColor);
        graphics.fill(x, y + h - 1, x + w, y + h, borderColor);
        graphics.fill(x, y, x + 1, y + h, borderColor);
        graphics.fill(x + w - 1, y, x + w, y + h, borderColor);

        graphics.centeredText(mc.font, label, x + w / 2, y + (h - 8) / 2, textColor);
    }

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
                    currentY += 19;
                }

                // 2. Компактная строка: координаты - N - [картинки руд]
                if (mc.player != null && mc.level != null && (ClientConfig.coordsHud || ClientConfig.oreCords)) {
                    int px = (int) Math.floor(mc.player.getX());
                    int py = (int) Math.floor(mc.player.getY());
                    int pz = (int) Math.floor(mc.player.getZ());
                    String dim = mc.level.dimension().toString();
                    String dir = getDirectionLetter(mc.player.getYRot());

                    ItemStack[] ores = ClientConfig.oreCords ? getOreIconsForHeight(py, dim) : new ItemStack[0];

                    StringBuilder sb = new StringBuilder();
                    if (ClientConfig.coordsHud) {
                        sb.append("§f").append(px).append(" ").append(py).append(" ").append(pz)
                          .append(" §7- §b").append(dir);
                        if (ores.length > 0) {
                            sb.append(" §7- ");
                        }
                    } else if (ores.length > 0) {
                        sb.append("§7Y=").append(py).append(" §7- ");
                    }

                    String textPart = sb.toString();
                    int textW = mc.font.width(textPart);
                    int iconsW = ores.length * 17;
                    int totalW = textW + iconsW + 12;
                    int boxH = ores.length > 0 ? 20 : 16;

                    graphics.fill(8, currentY, 8 + totalW, currentY + boxH, 0x900E0B1A);
                    graphics.fill(8, currentY, 10, currentY + boxH, 0xFF00E5FF);
                    graphics.text(mc.font, textPart, 14, currentY + (boxH - 8) / 2, 0xFFFFFFFF);

                    int iconX = 14 + textW;
                    for (ItemStack ore : ores) {
                        graphics.item(ore, iconX, currentY + 2);
                        iconX += 17;
                    }
                    currentY += boxH + 3;
                }

                // 3. Прочность брони и предметов в руках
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

                // 4. Золотая обводка насыщения поверх шкалы голода (как в AppleSkin)
                if (ClientConfig.saturationHud && mc.player != null && mc.gameMode != null && mc.gameMode.canHurtPlayer() && mc.player.getVehicle() == null) {
                    float saturation = mc.player.getFoodData().getSaturationLevel();
                    if (saturation > 0.0f) {
                        int screenW = mc.getWindow().getGuiScaledWidth();
                        int screenH = mc.getWindow().getGuiScaledHeight();
                        int right = screenW / 2 + 91;
                        int top = screenH - 39;

                        for (int i = 0; i < 10; i++) {
                            float satForIcon = saturation - (i * 2.0f);
                            if (satForIcon <= 0.0f) break;

                            int x = right - i * 8 - 9;
                            int y = top;
                            int goldColor = satForIcon >= 1.0f ? 0xFFFFD700 : 0xAAFFA000;

                            if (satForIcon >= 2.0f) {
                                // Полная золотая обводка ножки голода
                                graphics.fill(x, y, x + 9, y + 1, goldColor);
                                graphics.fill(x, y + 8, x + 9, y + 9, goldColor);
                                graphics.fill(x, y, x + 1, y + 9, goldColor);
                                graphics.fill(x + 8, y, x + 9, y + 9, goldColor);
                            } else {
                                // Половина золотой обводки (справа налево, как в ванильном голоде)
                                graphics.fill(x + 4, y, x + 9, y + 1, goldColor);
                                graphics.fill(x + 4, y + 8, x + 9, y + 9, goldColor);
                                graphics.fill(x + 8, y, x + 9, y + 9, goldColor);
                            }
                        }
                    }
                }

                // 5. Виджет Keystrokes в правом верхнем углу (без CPS)
                if (ClientConfig.keystrokes && mc.options != null) {
                    int screenW = mc.getWindow().getGuiScaledWidth();
                    int keySize = 20;
                    int gap = 2;
                    int blockW = keySize * 3 + gap * 2;
                    int startX = screenW - blockW - 8;
                    int startY = 8;

                    drawKeyBox(graphics, mc, startX + keySize + gap, startY, keySize, keySize, "W", mc.options.keyUp.isDown());
                    int row2Y = startY + keySize + gap;
                    drawKeyBox(graphics, mc, startX, row2Y, keySize, keySize, "A", mc.options.keyLeft.isDown());
                    drawKeyBox(graphics, mc, startX + keySize + gap, row2Y, keySize, keySize, "S", mc.options.keyDown.isDown());
                    drawKeyBox(graphics, mc, startX + (keySize + gap) * 2, row2Y, keySize, keySize, "D", mc.options.keyRight.isDown());

                    int row3Y = row2Y + keySize + gap;
                    int mouseW = (blockW - gap) / 2;
                    drawKeyBox(graphics, mc, startX, row3Y, mouseW, 16, "LMB", mc.options.keyAttack.isDown());
                    drawKeyBox(graphics, mc, startX + mouseW + gap, row3Y, blockW - mouseW - gap, 16, "RMB", mc.options.keyUse.isDown());

                    int row4Y = row3Y + 16 + gap;
                    drawKeyBox(graphics, mc, startX, row4Y, blockW, 14, "───", mc.options.keyJump.isDown());
                }

                // 6. ХП цели под прицелом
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
