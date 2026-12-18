package com.megaclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.Method;

public class ScreenHelper {
    private static Method openMethod;

    public static void open(Minecraft mc, Screen screen) {
        try {
            if (openMethod == null) {
                for (Method m : Minecraft.class.getDeclaredMethods()) {
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Screen.class && m.getReturnType() == void.class) {
                        m.setAccessible(true);
                        openMethod = m;
                        break;
                    }
                }
            }
            if (openMethod != null) {
                openMethod.invoke(mc, screen);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
