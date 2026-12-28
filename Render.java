package com.ytonclient;

import net.minecraft.client.gui.GuiGraphics;

public final class Render {
    public static final int CYAN = 0xFF22E4FF, EMERALD = 0xFF2EF2A0;

    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(x + in, y + i, x + w - in, y + i + 1, color);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
    }
    public static void glow(GuiGraphics g, int x, int y, int w, int h, int r, float strength) {
        for (int i = 3; i > 0; i--)
            round(g, x - i, y - i, w + i * 2, h + i * 2, r + i, ((int) (28 * strength) << 24) | (CYAN & 0xFFFFFF));
    }
    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = a >>> s & 255, cb = b >>> s & 255;
            out |= (int) (ca + (cb - ca) * t) << s;
        }
        return out;
    }
}
