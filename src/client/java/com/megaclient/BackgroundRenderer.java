package com.megaclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Random;

public class BackgroundRenderer {
    private static final float[][] STARS = new float[70][4];
    private static boolean initialized = false;

    public static void render(GuiGraphicsExtractor graphics, int width, int height) {
        if (!initialized) {
            Random r = new Random();
            for (int i = 0; i < STARS.length; i++) {
                STARS[i][0] = r.nextFloat();
                STARS[i][1] = r.nextFloat();
                STARS[i][2] = 0.0006f + r.nextFloat() * 0.0015f;
                STARS[i][3] = 1 + r.nextInt(2);
            }
            initialized = true;
        }

        graphics.fillGradient(0, 0, width, height, 0xFF0E0B1A, 0xFF1C1036);

        for (float[] star : STARS) {
            star[1] -= star[2];
            if (star[1] < 0) star[1] = 1.0f;
            int sx = (int) (star[0] * width);
            int sy = (int) (star[1] * height);
            int size = (int) star[3];
            graphics.fill(sx, sy, sx + size, sy + size, 0x88B388FF);
        }
    }
}
