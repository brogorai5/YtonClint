package com.ytonclient;

import com.ytonclient.Setting.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import java.util.*;

/** Left click a card to toggle it, right click for settings. Vanilla supplies the frosted blur. */
public class ClickGuiScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("ytonclient", "icon.png");
    private final Map<Module, Float> anim = new HashMap<>();
    private Category category = Category.ALL;
    private String search = "";
    private Module open;
    private NumberSetting dragging;
    private KeybindSetting binding;
    private int left, top, scroll;
    private long last = System.nanoTime();

    public ClickGuiScreen() { super(Component.literal("YTON Client")); }

    private List<Module> visible() {
        return ModuleManager.ALL.stream()
                .filter(m -> category == Category.ALL || m.category == category)
                .filter(m -> m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .toList();
    }
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private void button(GuiGraphics g, String s, int x, int y, int w, boolean lit) {
        Render.round(g, x, y, w, 18, 9, lit ? 0xE0168F8A : 0x60303A46);
        g.drawCenteredString(font, s, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        left = (width - 400) / 2;
        top = (height - 220) / 2;
        long now = System.nanoTime();
        float step = 1 - (float) Math.exp(-(now - last) / 1e9 * 16);
        last = now;

        Render.round(g, left, top, 400, 220, 12, 0xD00B1016);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, left + 8, top + 6, 0, 0, 24, 24, 24, 24);
        g.drawString(font, "YTON Client", left + 38, top + 14, Render.CYAN);
        Render.round(g, left + 120, top + 9, 110, 18, 9, 0x60303A46);
        g.drawString(font, search.isEmpty() ? "Type to search" : search, left + 128, top + 14,
                search.isEmpty() ? 0xFF8090A0 : 0xFFFFFFFF);
        button(g, Config.profile(), left + 238, top + 9, 70, false);
        button(g, "Edit HUD", left + 316, top + 9, 74, false);

        int i = 0;
        for (Category c : Category.values()) {
            int y = top + 40 + i++ * 24;
            button(g, c.name().charAt(0) + c.name().substring(1).toLowerCase(Locale.ROOT), left + 8, y, 72, c == category);
        }

        if (open != null) {
            g.drawString(font, open.name + " settings (Esc to go back)", left + 92, top + 40, Render.EMERALD);
            g.enableScissor(left + 90, top + 54, left + 392, top + 214);
            int y = top + 54 - scroll;
            for (Setting s : open.settings) {
                Render.round(g, left + 90, y, 300, 18, 5, 0x60303A46);
                if (s instanceof NumberSetting n)
                    Render.round(g, left + 90, y + 15, (int) (300 * (n.value - n.min) / (n.max - n.min)), 3, 1, Render.CYAN);
                g.drawString(font, s.name, left + 98, y + 5, 0xFFFFFFFF);
                String v = s == binding ? "Press a key" : s.display();
                g.drawString(font, v, left + 382 - font.width(v), y + 5,
                        s instanceof ColorSetting c ? c.get() | 0xFF000000 : Render.CYAN);
                y += 21;
            }
            g.disableScissor();
            return;
        }

        i = 0;
        g.enableScissor(left + 86, top + 36, left + 396, top + 214);
        for (Module m : visible()) {
            int x = left + 90 + (i % 3) * 102, y = top + 42 + (i / 3) * 35 - scroll;
            i++;
            float a = anim.getOrDefault(m, m.enabled ? 1f : 0f);
            a += ((m.enabled ? 1 : 0) - a) * step;
            anim.put(m, a);
            if (in(mx, my, x, y, 96, 31)) Render.glow(g, x, y, 96, 31, 7, 1);
            Render.round(g, x, y, 96, 31, 7, Render.mix(0xD0161E28, 0xD0133038, a));
            g.drawString(font, font.plainSubstrByWidth(m.name, 86), x + 6, y + 5, 0xFFFFFFFF);
            Render.round(g, x + 5, y + 17, 46, 11, 5, 0x80405060);
            g.drawString(font, "Settings", x + 8, y + 19, Render.CYAN, false);
            Render.round(g, x + 68, y + 18, 22, 10, 5, Render.mix(0xFF404A56, Render.EMERALD, a));
            Render.round(g, x + 70 + (int) (12 * a), y + 20, 6, 6, 3, 0xFFFFFFFF);
        }
        g.disableScissor();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        double mx = e.x(), my = e.y();
        if (in(mx, my, left + 238, top + 9, 70, 18)) { Config.nextProfile(); return true; }
        if (in(mx, my, left + 316, top + 9, 74, 18)) { minecraft.setScreen(new HudEditorScreen()); return true; }
        int i = 0;
        for (Category c : Category.values())
            if (in(mx, my, left + 8, top + 40 + i++ * 24, 72, 18)) { category = c; scroll = 0; open = null; binding = null; return true; }

        if (open != null) {
            if (!in(mx, my, left + 90, top + 54, 300, 160)) return true;
            int y = top + 54 - scroll;
            for (Setting s : open.settings) {
                if (in(mx, my, left + 90, y, 300, 18)) {
                    if (s instanceof BooleanSetting b) b.value = !b.value;
                    else if (s instanceof NumberSetting n) { dragging = n; slide(mx); }
                    else if (s instanceof ModeSetting m) m.next();
                    else if (s instanceof ColorSetting c) { if (e.button() == 1) c.chroma = !c.chroma; else c.next(); }
                    else if (s instanceof KeybindSetting k) binding = k;
                    return true;
                }
                y += 21;
            }
            return true;
        }
        if (!in(mx, my, left + 90, top + 36, 306, 178)) return true;
        i = 0;
        for (Module m : visible()) {
            if (in(mx, my, left + 90 + (i % 3) * 102, top + 42 + (i / 3) * 35 - scroll, 96, 31)) {
                int cx = left + 90 + (i % 3) * 102, cy = top + 42 + (i / 3) * 35 - scroll;
                if (e.button() == 1 || in(mx, my, cx + 5, cy + 17, 46, 11)) { open = m; scroll = 0; }
                else m.toggle();
                return true;
            }
            i++;
        }
        return true;
    }

    private void slide(double mx) {
        dragging.set(dragging.min + (dragging.max - dragging.min) * (mx - left - 90) / 300);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging != null) slide(e.x());
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) { dragging = null; return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = open != null ? open.settings.size() * 21 - 160 : (visible().size() + 2) / 3 * 35 - 170;
        scroll = Math.clamp(scroll - (int) (sy * 21), 0, Math.max(0, max));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        int key = e.key();
        if (binding != null) { binding.key = key == 256 ? -1 : key; binding = null; return true; }
        if (key == 256 && open != null) { scroll = 0; open = null; return true; }
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; return true; }
        return super.keyPressed(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (binding == null && open == null && search.length() < 16) { search += Character.toString(e.codepoint()); scroll = 0; }
        return true;
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean isPauseScreen() { return false; }
}
