package com.ytonclient;

import java.util.List;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;

public final class ModuleManager {
    public static final Modules.Zoom ZOOM = new Modules.Zoom();
    public static final List<Module> ALL = List.of(new Modules.Fps(), new Modules.Coordinates(),
            new Modules.Keystrokes(), new Modules.ToggleSprint(), new Modules.Fullbright(), ZOOM,
            Extras.cps(), Extras.ping(), Extras.clock(), Extras.memory(), Extras.serverIp(), Extras.speed(),
            Extras.compass(), new Extras.Armor(), new Extras.Potions(), Extras.combo(), Extras.reach(),
            new Extras.ToggleSneak(), new Extras.Weather(),
            More.day(), More.playtime(), More.rotation(), More.itemCount(), More.arrows(), More.biome(),
            More.packs(), More.CROSSHAIR, More.SCOREBOARD, More.BOSSBAR);

    static void tick(Minecraft mc) {
        for (Module m : ALL) {
            boolean down = m.keybind.key >= 0 && mc.screen == null
                    && GLFW.glfwGetKey(mc.getWindow().handle(), m.keybind.key) == GLFW.GLFW_PRESS;
            if (down && !m.keyWasDown) {
                m.toggle();
            }
            m.keyWasDown = down;
            m.tick();
        }
    }
}
