package com.lastclient;

import com.lastclient.module.Module;
import com.lastclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class LastClient implements ClientModInitializer {
    public static final String NAME = "LastClient";
    public static ModuleManager modules;
    private static boolean rShiftWasDown = false;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.world == null) return;
            long window = mc.getWindow().getHandle();

            // Меню на Right Shift
            boolean rs = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (rs && !rShiftWasDown && mc.currentScreen == null) {
                mc.setScreen(new ClickGui());
            }
            rShiftWasDown = rs;

            // Бинды модулей
            for (Module m : modules.all) {
                if (m.key == -1) continue;
                boolean down = GLFW.glfwGetKey(window, m.key) == GLFW.GLFW_PRESS;
                if (down && !m.keyWasDown && mc.currentScreen == null) m.toggle();
                m.keyWasDown = down;
            }

            modules.onTick(mc);
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of("lastclient", "hud"),
                (ctx, tickCounter) -> Hud.render(ctx)
        );
    }
}
