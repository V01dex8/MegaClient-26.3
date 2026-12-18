package com.megaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public class MegaClientMod implements ClientModInitializer {
    private static String getDirectionName(float yaw) {
        float rot = Mth.wrapDegrees(yaw);
        if (rot >= -45 && rot < 45) return "Юг (+Z)";
        if (rot >= 45 && rot < 135) return "Запад (-X)";
        if (rot >= -135 && rot < -45) return "Восток (+X)";
        return "Север (-Z)";
    }

    private static String getOresForHeight(int y, String dim) {
        if (dim.contains("the_end")) {
            return "§7В Энде руды не спавнятся";
        }
        if (dim.contains("the_nether")) {
            if (y >= 8 && y <= 22) return "§5Древние обломки (пик Y=15)§7, §6Золото§7, §fКварц";
            return "§fНезер-кварц§7, §6Незер-золото";
        }
        // Обычный мир (Overworld)
        if (y <= -54) return "§bАлмазы (пик Y=-59)§7, §cРедстоун";
        if (y <= -16) return "§bАлмазы§7, §cРедстоун§7, §6Золото§7, §9Лазурит";
        if (y <= 16)  return "§fЖелезо (пик Y=16)§7, §9Лазурит (пик Y=-1)§7, §6Золото";
        if (y <= 48)  return "§6Медь (пик Y=48)§7, §fЖелезо§7, §8Уголь";
        if (y <= 96)  return "§8Уголь (пик Y=96)§7, §fЖелезо§7, §aИзумруды (горы)";
        return "§8Уголь§7, §fЖелезо (горы Y=232)§7, §aИзумруды (горы)";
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
                    currentY += 20;
                }

                // 2. Координаты, компас и ore_cords
                if (mc.player != null && mc.level != null) {
                    int px = (int) Math.floor(mc.player.getX());
                    int py = (int) Math.floor(mc.player.getY());
                    int pz = (int) Math.floor(mc.player.getZ());
                    String dim = mc.level.dimension().toString();

                    if (ClientConfig.coordsHud) {
                        String dir = getDirectionName(mc.player.getYRot());
                        String coordLine = String.format("§dXYZ: §f%d §7/ §b%d §7/ §f%d §8| §e%s", px, py, pz, dir);
                        int cw = mc.font.width(coordLine) + 14;

                        graphics.fill(8, currentY, 8 + cw, currentY + 16, 0x900E0B1A);
                        graphics.fill(8, currentY, 10, currentY + 16, 0xFF00E5FF);
                        graphics.text(mc.font, coordLine, 14, currentY + 4, 0xFFFFFFFF);
                        currentY += 18;

                        // Пересчёт координат для портала (Ад <-> Обычный мир)
                        if (dim.contains("overworld")) {
                            String netherLine = String.format("§cАд (портал): §f%d §7/ §f%d", px / 8, pz / 8);
                            int nw = mc.font.width(netherLine) + 14;
                            graphics.fill(8, currentY, 8 + nw, currentY + 15, 0x900E0B1A);
                            graphics.fill(8, currentY, 10, currentY + 15, 0xFFFF1744);
                            graphics.text(mc.font, netherLine, 14, currentY + 3, 0xFFFFFFFF);
                            currentY += 17;
                        } else if (dim.contains("the_nether")) {
                            String owLine = String.format("§aОбычный мир: §f%d §7/ §f%d", px * 8, pz * 8);
                            int ow = mc.font.width(owLine) + 14;
                            graphics.fill(8, currentY, 8 + ow, currentY + 15, 0x900E0B1A);
                            graphics.fill(8, currentY, 10, currentY + 15, 0xFF00E676);
                            graphics.text(mc.font, owLine, 14, currentY + 3, 0xFFFFFFFF);
                            currentY += 17;
                        }
                    }

                    if (ClientConfig.oreCords) {
                        String oreText = "§6⛏ Руды (Y=" + py + "): " + getOresForHeight(py, dim);
                        int ow = mc.font.width(oreText) + 14;
                        graphics.fill(8, currentY, 8 + ow, currentY + 16, 0x900E0B1A);
                        graphics.fill(8, currentY, 10, currentY + 16, 0xFFFFD600);
                        graphics.text(mc.font, oreText, 14, currentY + 4, 0xFFFFFFFF);
                        currentY += 20;
                    }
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

                // 4. ХП цели под прицелом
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
