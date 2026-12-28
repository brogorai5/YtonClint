package com.ytonclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

public final class Extras {
    private static int combo;
    private static long lastHit;
    private static double reach;

    static void onHit() {
        Minecraft mc = Minecraft.getInstance();
        combo++;
        lastHit = System.currentTimeMillis();
        if (mc.player != null && mc.hitResult != null)
            reach = mc.player.getEyePosition().distanceTo(mc.hitResult.getLocation());
    }

    /** A one-line HUD module. */
    static final class Line extends Module.Hud {
        private final Supplier<String> value;
        private final Setting.BooleanSetting brackets = add(new Setting.BooleanSetting("Brackets", false));
        Line(String name, int x, int y, Supplier<String> value) { super(name, x, y); this.value = value; }
        protected void draw(GuiGraphics g) {
            String s = brackets.value ? "[" + value.get() + "]" : value.get();
            width = mc.font.width(s) + 10;
            label(g, s, 5, 4);
        }
    }

    static Line cps() {
        var clicks = new java.util.ArrayDeque<Long>();
        boolean[] was = {false};
        return new Line("CPS Counter", 130, 6, () -> {
            Minecraft mc = Minecraft.getInstance();
            boolean down = GLFW.glfwGetMouseButton(mc.getWindow().handle(), 0) == GLFW.GLFW_PRESS;
            long now = System.currentTimeMillis();
            if (down && !was[0] && mc.screen == null) clicks.add(now);
            was[0] = down;
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
            return clicks.size() + " CPS";
        });
    }
    static Line ping() {
        return new Line("Ping", 190, 6, () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.getConnection() == null) return "0 ms";
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            return (info == null ? 0 : info.getLatency()) + " ms";
        });
    }
    static Line clock() {
        var twelve = new Setting.BooleanSetting("12-hour", false);
        Line line = new Line("Clock", 250, 6, () -> LocalTime.now().format(DateTimeFormatter.ofPattern(twelve.value ? "h:mm a" : "HH:mm")));
        line.settings.add(twelve);
        return line;
    }
    static Line memory() {
        return new Line("Memory", 300, 6, () -> {
            Runtime r = Runtime.getRuntime();
            return "RAM " + (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "%";
        });
    }
    static Line serverIp() {
        return new Line("Server IP", 130, 26, () -> {
            var server = Minecraft.getInstance().getCurrentServer();
            return server == null ? "Singleplayer" : server.ip;
        });
    }
    static Line speed() {
        return new Line("Speedometer", 130, 46, () -> {
            var p = Minecraft.getInstance().player;
            double v = p == null ? 0 : Math.hypot(p.getX() - p.xo, p.getZ() - p.zo) * 20;
            return String.format("%.2f BPS", v);
        });
    }
    static Line compass() {
        return new Line("Direction HUD", 130, 66, () -> {
            var p = Minecraft.getInstance().player;
            int yaw = p == null ? 0 : Math.floorMod(Math.round(p.getYRot()), 360);
            String[] d = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            return d[(yaw + 22) / 45 % 8] + " " + yaw + "\u00B0";
        });
    }
    static Line combo() {
        return new Line("Combo Counter", 130, 86, () -> {
            var p = Minecraft.getInstance().player;
            if (System.currentTimeMillis() - lastHit > 3000 || p != null && p.hurtTime > 0) combo = 0;
            return combo + " Combo";
        });
    }
    static Line reach() {
        return new Line("Reach Display", 130, 106, () -> String.format("%.2f blocks",
                System.currentTimeMillis() - lastHit > 3000 ? 0 : reach));
    }

    static final class Armor extends Module.Hud {
        private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        Armor() { super("Armor Status", 250, 30); width = 54; height = 92; }
        protected void draw(GuiGraphics g) {
            if (mc.player == null) return;
            int y = 2;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack item = mc.player.getItemBySlot(slot);
                if (item.isEmpty()) continue;
                g.renderItem(item, 2, y);
                if (item.isDamageableItem()) {
                    int left = item.getMaxDamage() - item.getDamageValue();
                    boolean low = left * 10 < item.getMaxDamage();
                    g.drawString(mc.font, String.valueOf(left), 22, y + 4, low ? 0xFFFF5555 : text.get(), shadow.value);
                }
                y += 18;
            }
        }
    }

    static final class Potions extends Module.Hud {
        Potions() { super("Potion Effects", 6, 180); width = 120; height = 16; }
        protected void draw(GuiGraphics g) {
            if (mc.player == null) return;
            int y = 4;
            for (MobEffectInstance e : mc.player.getActiveEffects()) {
                if (!e.isVisible() && e.isInfiniteDuration()) continue;
                int sec = e.getDuration() / 20;
                String time = e.isInfiniteDuration() ? "\u221E" : String.format("%d:%02d", sec / 60, sec % 60);
                label(g, e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, 5, y);
                y += 11;
            }
            height = Math.max(16, y + 2);
        }
    }

    static final class ToggleSneak extends Module {
        ToggleSneak() { super("Toggle Sneak", Category.MECHANICS); }
        @Override public void tick() {
            if (enabled && mc.player != null && mc.screen == null) mc.options.keyShift.setDown(true);
        }
        @Override public void onDisable() { mc.options.keyShift.setDown(false); }
    }

    static final class Weather extends Module {
        private final Setting.ModeSetting mode = add(new Setting.ModeSetting("Weather", "Clear", "Rain", "Thunder"));
        Weather() { super("Weather Changer", Category.VISUALS); }
        @Override public void tick() {
            if (!enabled || mc.level == null) return;
            mc.level.setRainLevel(mode.get().equals("Clear") ? 0 : 1);
            mc.level.setThunderLevel(mode.get().equals("Thunder") ? 1 : 0);
        }
    }
}
