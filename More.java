package com.ytonclient;

import com.ytonclient.Setting.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;

public final class More {
    static final class Crosshair extends Module {
        final NumberSetting size = add(new NumberSetting("Size", 4, 1, 12, 1));
        final NumberSetting gap = add(new NumberSetting("Gap", 2, 0, 10, 1));
        final NumberSetting thick = add(new NumberSetting("Thickness", 1, 1, 4, 1));
        final BooleanSetting dot = add(new BooleanSetting("Center dot", false));
        final ColorSetting color = add(new ColorSetting("Color", Render.CYAN));
        Crosshair() { super("Custom Crosshair", Category.VISUALS); }
        void draw(GuiGraphics g) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, c = color.get();
            int s = (int) size.value, gp = (int) gap.value, t = (int) thick.value, h = t / 2;
            g.fill(cx - gp - s, cy - h, cx - gp, cy - h + t, c);
            g.fill(cx + gp + 1, cy - h, cx + gp + 1 + s, cy - h + t, c);
            g.fill(cx - h, cy - gp - s, cx - h + t, cy - gp, c);
            g.fill(cx - h, cy + gp + 1, cx - h + t, cy + gp + 1 + s, c);
            if (dot.value) g.fill(cx - h, cy - h, cx - h + t, cy - h + t, c);
        }
    }
    static final Crosshair CROSSHAIR = new Crosshair();
    static final Module SCOREBOARD = new Module("Hide Scoreboard", Category.VISUALS);
    static final Module BOSSBAR = new Module("Hide Boss Bar", Category.VISUALS);

    static void registerHud() {
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, tick) -> {
            if (!CROSSHAIR.enabled) original.render(g, tick);
            else if (Minecraft.getInstance().options.getCameraType().isFirstPerson()) CROSSHAIR.draw(g);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (g, tick) -> {
            if (!SCOREBOARD.enabled) original.render(g, tick);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> (g, tick) -> {
            if (!BOSSBAR.enabled) original.render(g, tick);
        });
    }

    private static Minecraft mc() { return Minecraft.getInstance(); }

    static Extras.Line day() {
        return new Extras.Line("Day Counter", 130, 126,
                () -> "Day " + (mc().level == null ? 0 : mc().level.getDayTime() / 24000));
    }
    static Extras.Line playtime() {
        long start = System.currentTimeMillis();
        return new Extras.Line("Playtime", 130, 146, () -> {
            long s = (System.currentTimeMillis() - start) / 1000;
            return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
        });
    }
    static Extras.Line rotation() {
        return new Extras.Line("Yaw and Pitch", 130, 166, () -> {
            var p = mc().player;
            return p == null ? "0 / 0" : String.format("%.1f / %.1f", p.getYRot() % 360, p.getXRot());
        });
    }
    static Extras.Line itemCount() {
        return new Extras.Line("Item Counter", 130, 186, () -> {
            var p = mc().player;
            if (p == null || p.getMainHandItem().isEmpty()) return "0 held";
            return p.getInventory().countItem(p.getMainHandItem().getItem()) + " held";
        });
    }
    static Extras.Line arrows() {
        return new Extras.Line("Arrow Counter", 250, 126, () -> {
            var p = mc().player;
            return (p == null ? 0 : p.getInventory().countItem(Items.ARROW)) + " arrows";
        });
    }
    static Extras.Line biome() {
        return new Extras.Line("Biome", 250, 146, () -> {
            var m = mc();
            if (m.level == null || m.player == null) return "Biome";
            return m.level.getBiome(m.player.blockPosition()).unwrapKey()
                    .map(k -> k.identifier().getPath()).orElse("unknown");
        });
    }
    static Extras.Line packs() {
        return new Extras.Line("Pack Display", 250, 166, () -> {
            String last = "Default";
            for (var pack : mc().getResourcePackRepository().getSelectedPacks()) last = pack.getTitle().getString();
            return last;
        });
    }
}
