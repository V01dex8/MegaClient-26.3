package com.megaclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.Method;

public class ScreenHelper {
    private static Method setScreenMethod;

    public static void open(Minecraft mc, Screen screen) {
        try {
            if (setScreenMethod == null) {
                for (Method m : Minecraft.class.getDeclaredMethods()) {
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Screen.class && m.getReturnType() == void.class) {
                        String name = m.getName().toLowerCase();
                        if (name.contains("friend") || name.contains("social") || name.contains("overlay")) {
                            continue;
                        }
                        if (name.equals("setscreen") || name.equals("setscreenandshow") || name.equals("openscreen") || name.startsWith("set")) {
                            m.setAccessible(true);
                            setScreenMethod = m;
                            break;
                        }
                    }
                }
            }
            if (setScreenMethod != null) {
                setScreenMethod.invoke(mc, screen);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
