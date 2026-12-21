package com.lastclient;

import com.lastclient.module.Category;
import com.lastclient.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Меню LastClient. Ввод читается напрямую через GLFW,
 * поэтому не зависит от изменений API экранов между версиями.
 */
public class ClickGui extends Screen {
    private static final int W = 400, H = 260;
    private static final int SIDE = 96, HEADER = 30;

    private static final int BG        = 0xFF12121A;
    private static final int OUTLINE   = 0xFF2A2A3A;
    private static final int SIDEBAR   = 0xFF0E0E15;
    private static final int ROW       = 0xFF1C1C28;
    private static final int ROW_HOVER = 0xFF252535;
    private static final int TRACK_OFF = 0xFF3A3A4C;
    private static final int GRAY      = 0xFF8A8AA0;

    private Category tab = Category.COMBAT;
    private Module binding = null;

    private boolean prevLmb = true, prevRmb = true, prevRShift = true;
    private final boolean[] prevKeys = new boolean[400];

    public ClickGui() {
        super(Text.literal("LastClient"));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta); // фон (размытие) рисует сам экран

        long win = client.getWindow().getHandle();
        boolean lmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean lClick = lmb && !prevLmb;
        boolean rClick = rmb && !prevRmb;
        prevLmb = lmb;
        prevRmb = rmb;

        pollKeys(win);

        int x0 = (width - W) / 2;
        int y0 = (height - H) / 2;

        // Окно
        Draw.rr(ctx, x0 - 1, y0 - 1, W + 2, H + 2, 7, OUTLINE);
        Draw.rr(ctx, x0, y0, W, H, 6, BG);

        // Сайдбар
        Draw.rr(ctx, x0, y0, SIDE, H, 6, SIDEBAR);
        ctx.fill(x0 + SIDE - 6, y0, x0 + SIDE, y0 + H, SIDEBAR);

        // Логотип
        int lw = textRenderer.getWidth("Last");
        ctx.drawTextWithShadow(textRenderer, "Last", x0 + 12, y0 + 12, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "Client", x0 + 12 + lw, y0 + 12, Draw.ACCENT);
        ctx.fill(x0 + 12, y0 + 26, x0 + SIDE - 12, y0 + 27, OUTLINE);

        // Вкладки
        int ty = y0 + HEADER + 8;
        for (Category c : Category.values()) {
            boolean sel = c == tab;
            boolean hov = mx >= x0 + 8 && mx <= x0 + SIDE - 8 && my >= ty && my <= ty + 22;
            if (sel) {
                Draw.rr(ctx, x0 + 8, ty, SIDE - 16, 22, 4, 0xFF2A1F40);
                ctx.fill(x0 + 8, ty + 5, x0 + 10, ty + 17, Draw.ACCENT);
            } else if (hov) {
                Draw.rr(ctx, x0 + 8, ty, SIDE - 16, 22, 4, ROW);
            }
            ctx.drawTextWithShadow(textRenderer, c.label, x0 + 18, ty + 7, sel ? 0xFFFFFFFF : GRAY);
            if (hov && lClick) tab = c;
            ty += 26;
        }

        // Заголовок вкладки
        int cx = x0 + SIDE + 12;
        int cw = W - SIDE - 24;
        ctx.drawTextWithShadow(textRenderer, tab.label, cx, y0 + 12, 0xFFFFFFFF);
        ctx.fill(cx, y0 + 26, cx + cw, y0 + 27, OUTLINE);

        // Модули
        List<Module> list = LastClient.modules.in(tab);
        int ry = y0 + HEADER + 8;
        for (Module m : list) {
            m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.3f;

            boolean hov = mx >= cx && mx <= cx + cw && my >= ry && my <= ry + 32;
            Draw.rr(ctx, cx, ry, cw, 32, 5, hov ? ROW_HOVER : ROW);

            ctx.drawTextWithShadow(textRenderer, m.name, cx + 10, ry + 7, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, m.desc, cx + 10, ry + 18, GRAY);

            // Переключатель
            int sx = cx + cw - 34, sy = ry + 10;
            Draw.rr(ctx, sx, sy, 24, 12, 6, Draw.lerp(TRACK_OFF, Draw.ACCENT, m.anim));
            int kx = sx + 2 + Math.round(12 * m.anim);
            Draw.rr(ctx, kx, sy + 2, 8, 8, 4, 0xFFFFFFFF);

            // Бинд (только у модулей с клавишей)
            if (m.category != Category.VISUAL) {
                String b = (binding == m) ? "..." : keyName(m.key);
                String txt = "[" + b + "]";
                int bw = textRenderer.getWidth(txt);
                ctx.drawTextWithShadow(textRenderer, txt, sx - bw - 8, ry + 12,
                        binding == m ? Draw.ACCENT : GRAY);
            }

            if (hov && lClick) m.toggle();
            if (hov && rClick && m.category != Category.VISUAL) binding = m;

            ry += 38;
        }

        // Подсказка
        String hint = "ЛКМ - вкл/выкл  |  ПКМ - бинд  |  ESC - сбросить бинд  |  RShift - закрыть";
        ctx.drawTextWithShadow(textRenderer, hint, x0 + 8, y0 + H + 6, GRAY);
    }

    private void pollKeys(long win) {
        // Right Shift закрывает меню (если не назначаем бинд)
        boolean rs = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (binding == null && rs && !prevRShift) {
            prevRShift = rs;
            close();
            return;
        }
        prevRShift = rs;

        for (int k = 32; k < prevKeys.length; k++) {
            boolean down = GLFW.glfwGetKey(win, k) == GLFW.GLFW_PRESS;
            if (binding != null && down && !prevKeys[k]) {
                binding.key = (k == GLFW.GLFW_KEY_ESCAPE) ? -1 : k;
                binding.keyWasDown = true;
                binding = null;
            }
            prevKeys[k] = down;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return binding == null;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String keyName(int key) {
        if (key == -1) return "NONE";
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null) return n.toUpperCase();
        return switch (key) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            default -> "KEY" + key;
        };
    }
}
