package com.ytonclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag to move, scroll to scale, right click to toggle the background. */
public class HudEditorScreen extends Screen {
    private Module.Hud drag;
    private double grabX, grabY;

    public HudEditorScreen() { super(Component.literal("HUD Editor")); }

    private static int w(Module.Hud h) { return (int) (h.width * h.scale.value); }
    private static int h(Module.Hud h) { return (int) (h.height * h.scale.value); }
    private Module.Hud at(double mx, double my) {
        for (Module m : ModuleManager.ALL)
            if (m instanceof Module.Hud h && h.enabled && mx >= h.x && my >= h.y && mx < h.x + w(h) && my < h.y + h(h)) return h;
        return null;
    }
    /** Snaps to the start edge, centre or end edge when within 5 px. */
    private static int snap(int pos, int size, int screen) {
        for (int target : new int[]{0, (screen - size) / 2, screen - size})
            if (Math.abs(pos - target) <= 5) return target;
        return Math.clamp(pos, 0, Math.max(0, screen - size));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        for (int x = 0; x < width; x += 20) g.fill(x, 0, x + 1, height, 0x1822E4FF);
        for (int y = 0; y < height; y += 20) g.fill(0, y, width, y + 1, 0x1822E4FF);
        g.fill(width / 2, 0, width / 2 + 1, height, 0x6022E4FF);
        g.fill(0, height / 2, width, height / 2 + 1, 0x6022E4FF);
        for (Module m : ModuleManager.ALL)
            if (m instanceof Module.Hud h && h.enabled) {
                if (h == drag || h == at(mx, my)) Render.glow(g, h.x, h.y, w(h), h(h), 4, 1);
                h.render(g);
            }
        if (drag != null) g.drawString(font, drag.x + ", " + drag.y, mx + 8, my + 8, Render.EMERALD);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        Module.Hud h = at(e.x(), e.y());
        if (h == null) return true;
        if (e.button() == 1) h.background.value = !h.background.value;
        else { drag = h; grabX = e.x() - h.x; grabY = e.y() - h.y; }
        return true;
    }
    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (drag != null) {
            drag.x = snap((int) (e.x() - grabX), w(drag), width);
            drag.y = snap((int) (e.y() - grabY), h(drag), height);
        }
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) { drag = null; return true; }
    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        Module.Hud h = at(mx, my);
        if (h != null) h.scale.set(h.scale.value + sy * 0.05);
        return true;
    }
    @Override public void removed() { Config.save(); }
    @Override public boolean isPauseScreen() { return false; }
}
