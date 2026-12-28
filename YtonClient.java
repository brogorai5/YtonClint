package com.ytonclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class YtonClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ytonclient", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ytonclient.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        KeyMapping zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ytonclient.zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
        Config.load();
        More.registerHud();
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) Extras.onHit();
            return net.minecraft.world.InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) if (mc.screen == null) mc.setScreen(new ClickGuiScreen());
            Modules.Zoom.held = zoom.isDown();
            ModuleManager.tick(mc);
            if (mc.screen != null && mc.screen.getClass() == net.minecraft.client.gui.screens.TitleScreen.class)
                mc.setScreen(new YtonTitleScreen());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ytonclient", "hud"), (g, tick) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.options.hideGui || mc.screen instanceof HudEditorScreen) return;
            for (Module m : ModuleManager.ALL)
                if (m instanceof Module.Hud h && h.enabled) h.render(g);
        });
    }
}
