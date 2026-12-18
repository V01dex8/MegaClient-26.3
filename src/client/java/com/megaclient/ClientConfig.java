package com.megaclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class ClientConfig {
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "megaclient.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static boolean showTargetHp = true;
    public static boolean enableTrail = true;
    public static boolean fpsBoost = true;
    public static boolean armorHud = true;
    public static boolean coordsHud = true;
    public static boolean oreCords = true;
    public static boolean fullbright = true;
    public static boolean enableHalo = true;
    public static boolean hitParticles = true;
    public static boolean keystrokes = true;
    public static boolean saturationHud = true;
    public static int colorIndex = 0;

    public static final int[] COLORS = {0x9D00FF, 0x00E5FF, 0xFF1744, 0x00E676, 0xFFD600, 0xFFFFFF, -1};
    public static final String[] COLOR_NAMES = {"Фиолетовый", "Голубой", "Красный", "Зелёный", "Золотой", "Белый", "Радуга (RGB)"};

    public static int getTrailColor() {
        int val = COLORS[colorIndex % COLORS.length];
        if (val == -1) {
            float hue = (System.currentTimeMillis() % 2500L) / 2500.0f;
            return Color.HSBtoRGB(hue, 0.95f, 1.0f) & 0xFFFFFF;
        }
        return val;
    }

    public static String getColorName() {
        return COLOR_NAMES[colorIndex % COLOR_NAMES.length];
    }

    public static void nextColor() {
        colorIndex = (colorIndex + 1) % COLORS.length;
        save();
    }

    public static void applyFpsSettings() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        if (fpsBoost) {
            mc.options.entityShadows().set(false);
            mc.options.biomeBlendRadius().set(0);
            mc.options.entityDistanceScaling().set(0.5);
        } else {
            mc.options.entityShadows().set(true);
            mc.options.biomeBlendRadius().set(2);
            mc.options.entityDistanceScaling().set(1.0);
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            Data data = new Data();
            data.showTargetHp = showTargetHp;
            data.enableTrail = enableTrail;
            data.fpsBoost = fpsBoost;
            data.armorHud = armorHud;
            data.coordsHud = coordsHud;
            data.oreCords = oreCords;
            data.fullbright = fullbright;
            data.enableHalo = enableHalo;
            data.hitParticles = hitParticles;
            data.keystrokes = keystrokes;
            data.saturationHud = saturationHud;
            data.colorIndex = colorIndex;
            GSON.toJson(data, writer);
        } catch (Exception ignored) {}
    }

    public static void load() {
        if (!FILE.exists()) return;
        try (FileReader reader = new FileReader(FILE)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data != null) {
                showTargetHp = data.showTargetHp;
                enableTrail = data.enableTrail;
                fpsBoost = data.fpsBoost;
                armorHud = data.armorHud;
                coordsHud = data.coordsHud;
                oreCords = data.oreCords;
                fullbright = data.fullbright;
                enableHalo = data.enableHalo;
                hitParticles = data.hitParticles;
                keystrokes = data.keystrokes;
                saturationHud = data.saturationHud;
                colorIndex = data.colorIndex;
            }
        } catch (Exception ignored) {}
    }

    private static class Data {
        boolean showTargetHp = true;
        boolean enableTrail = true;
        boolean fpsBoost = true;
        boolean armorHud = true;
        boolean coordsHud = true;
        boolean oreCords = true;
        boolean fullbright = true;
        boolean enableHalo = true;
        boolean hitParticles = true;
        boolean keystrokes = true;
        boolean saturationHud = true;
        int colorIndex = 0;
    }
}
