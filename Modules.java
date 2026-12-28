package com.ytonclient;

import com.ytonclient.Setting.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.*;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public final class Modules {
    static final class Fps extends Module.Hud {
        final BooleanSetting brackets = add(new BooleanSetting("Brackets", true));
        Fps() { super("FPS Counter", 6, 6); enabled = true; }
        protected void draw(GuiGraphics g) {
            String s = mc.getFps() + " FPS";
            if (brackets.value) s = "[" + s + "]";
            width = mc.font.width(s) + 10;
            label(g, s, 5, 4);
        }
    }

    static final class Coordinates extends Module.Hud {
        Coordinates() { super("Coordinates", 6, 28); width = 110; height = 46; }
        protected void draw(GuiGraphics g) {
            if (mc.player == null) return;
            label(g, "X: " + mc.player.getBlockX(), 5, 4);
            label(g, "Y: " + mc.player.getBlockY(), 5, 14);
            label(g, "Z: " + mc.player.getBlockZ(), 5, 24);
            label(g, "Facing " + mc.player.getDirection().getName(), 5, 34);
        }
    }

    static final class Keystrokes extends Module.Hud {
        private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
        private boolean leftWas, rightWas;
        Keystrokes() { super("Keystrokes + CPS", 6, 82); width = 64; height = 84; background.value = false; }

        private int cps(ArrayDeque<Long> clicks, boolean down, boolean was) {
            long now = System.currentTimeMillis();
            if (down && !was && mc.screen == null) clicks.add(now);
            while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
            return clicks.size();
        }
        private void key(GuiGraphics g, String s, int px, int py, int w, boolean down) {
            Render.round(g, px, py, w, 20, 4, down ? 0xC022E4FF : backColor.get());
            label(g, s, px + (w - mc.font.width(s)) / 2, py + 6);
        }
        protected void draw(GuiGraphics g) {
            long window = mc.getWindow().handle();
            boolean l = GLFW.glfwGetMouseButton(window, 0) == GLFW.GLFW_PRESS;
            boolean r = GLFW.glfwGetMouseButton(window, 1) == GLFW.GLFW_PRESS;
            int lc = cps(left, l, leftWas), rc = cps(right, r, rightWas);
            leftWas = l;
            rightWas = r;
            KeyMapping[] k = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyDown, mc.options.keyRight};
            key(g, "W", 22, 0, 20, k[0].isDown());
            key(g, "A", 0, 22, 20, k[1].isDown());
            key(g, "S", 22, 22, 20, k[2].isDown());
            key(g, "D", 44, 22, 20, k[3].isDown());
            key(g, "L " + lc, 0, 44, 31, l);
            key(g, "R " + rc, 33, 44, 31, r);
            key(g, "Space", 0, 66, 64, mc.options.keyJump.isDown());
        }
    }

    static final class ToggleSprint extends Module {
        ToggleSprint() { super("Toggle Sprint", Category.MECHANICS); }
        @Override public void tick() {
            if (enabled && mc.player != null && mc.screen == null) mc.options.keySprint.setDown(true);
        }
        @Override public void onDisable() { mc.options.keySprint.setDown(false); }
    }

    static final class Fullbright extends Module {
        private boolean applied;
        Fullbright() { super("Fullbright", Category.VISUALS); }
        @Override public void tick() {
            if (mc.player == null) { applied = false; return; }
            if (enabled && !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
                applied = true;
            } else if (!enabled && applied) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
                applied = false;
            }
        }
    }

    public static final class Zoom extends Module {
        public static boolean held;
        final NumberSetting amount = add(new NumberSetting("Zoom level", 4, 2, 10, 0.5));
        final BooleanSetting smooth = add(new BooleanSetting("Smooth zoom", true));
        private float current = 1;
        private long last = System.nanoTime();
        Zoom() { super("Zoom", Category.VISUALS); enabled = true; }
        public float apply(float fov) {
            long now = System.nanoTime();
            float dt = Math.min((now - last) / 1e9f, 0.1f);
            last = now;
            float target = enabled && held ? (float) amount.value : 1;
            current = smooth.value ? current + (target - current) * (1 - (float) Math.exp(-14 * dt)) : target;
            return fov / current;
        }
    }
}
