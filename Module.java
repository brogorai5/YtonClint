package com.ytonclient;

import com.ytonclient.Setting.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.*;

public class Module {
    protected static final Minecraft mc = Minecraft.getInstance();
    public final String name;
    public final Category category;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();
    public final KeybindSetting keybind;
    boolean keyWasDown;

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
        keybind = add(new KeybindSetting("Toggle key"));
    }
    protected <T extends Setting> T add(T s) { settings.add(s); return s; }
    public void tick() {}
    public void onDisable() {}
    public void toggle() {
        enabled = !enabled;
        if (!enabled) onDisable();
    }

    /** A module that draws on the HUD and can be moved in the editor. */
    public abstract static class Hud extends Module {
        public int x, y, width = 60, height = 16;
        public final NumberSetting scale = add(new NumberSetting("Scale", 1, 0.5, 3, 0.05));
        public final ColorSetting text = add(new ColorSetting("Text color", 0xFFFFFFFF));
        public final BooleanSetting shadow = add(new BooleanSetting("Text shadow", true));
        public final BooleanSetting background = add(new BooleanSetting("Background", true));
        public final ColorSetting backColor = add(new ColorSetting("Background color", 0x9010161C));
        public final BooleanSetting border = add(new BooleanSetting("Border", false));
        public final ColorSetting borderColor = add(new ColorSetting("Border color", 0xFF22E4FF));
        public final NumberSetting thickness = add(new NumberSetting("Border thickness", 1, 1, 3, 1));

        protected Hud(String name, int x, int y) { super(name, name.matches("Armor Status|Potion Effects|Combo Counter|Reach Display") ? Category.COMBAT : Category.HUD); this.x = x; this.y = y; }
        protected abstract void draw(GuiGraphics g);

        public void render(GuiGraphics g) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            float s = (float) scale.value;
            g.pose().scale(s, s);
            int t = (int) thickness.value;
            if (border.value) Render.round(g, -t, -t, width + t * 2, height + t * 2, 4 + t, borderColor.get());
            if (background.value) Render.round(g, 0, 0, width, height, 4, backColor.get());
            draw(g);
            g.pose().popMatrix();
        }
        protected void label(GuiGraphics g, String s, int px, int py) {
            g.drawString(mc.font, s, px, py, text.get(), shadow.value);
        }
    }
}
