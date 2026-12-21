package com.lastclient;

import com.lastclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

public class Hud {
    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || LastClient.modules == null) return;

        // Ватермарка
        if (LastClient.modules.watermark.enabled) {
            String last = "Last";
            String client = "Client";
            String info = "  |  " + mc.getCurrentFps() + " FPS";
            int w1 = mc.textRenderer.getWidth(last);
            int w2 = mc.textRenderer.getWidth(client);
            int w3 = mc.textRenderer.getWidth(info);
            int w = w1 + w2 + w3 + 14;
            Draw.rr(ctx, 4, 4, w, 16, 4, 0xC014141C);
            ctx.fill(4, 8, 6, 16, Draw.ACCENT);
            ctx.drawTextWithShadow(mc.textRenderer, last, 11, 8, 0xFFFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, client, 11 + w1, 8, Draw.ACCENT);
            ctx.drawTextWithShadow(mc.textRenderer, info, 11 + w1 + w2, 8, 0xFF9A9AAA);
        }

        // Список включённых модулей справа
        if (LastClient.modules.arrayList.enabled) {
            List<Module> on = new ArrayList<>();
            for (Module m : LastClient.modules.all) {
                if (m.enabled && !m.hidden) on.add(m);
            }
            on.sort((a, b) -> mc.textRenderer.getWidth(b.name) - mc.textRenderer.getWidth(a.name));

            int sw = ctx.getScaledWindowWidth();
            int y = 4;
            for (Module m : on) {
                int tw = mc.textRenderer.getWidth(m.name);
                ctx.fill(sw - tw - 10, y, sw, y + 12, 0xA014141C);
                ctx.fill(sw - 2, y, sw, y + 12, Draw.ACCENT);
                ctx.drawTextWithShadow(mc.textRenderer, m.name, sw - tw - 6, y + 2, 0xFFFFFFFF);
                y += 12;
            }
        }
    }
}
