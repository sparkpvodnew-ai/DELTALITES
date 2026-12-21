package com.lastclient.module;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Авто-спринт при ходьбе вперёд", Category.MOVEMENT, GLFW.GLFW_KEY_V);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        if (mc.options.forwardKey.isPressed() && !mc.player.horizontalCollision && !mc.player.isSneaking()) {
            mc.player.setSprinting(true);
        }
    }
}
