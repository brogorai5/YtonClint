package com.ytonclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class YtonTitleScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("ytonclient", "icon.png");
    private static final String[] BUTTONS = {"Singleplayer", "Multiplayer", "Mods", "Options", "Quit"};
    private final float[] hover = new float[BUTTONS.length];
    private long last = System.nanoTime();

    public YtonTitleScreen() { super(Component.literal("YTON Client")); }

    private int buttonY(int i) { return height / 2 - 20 + i * 24; }
    private boolean over(double mx, double my, int i) {
        return Math.abs(mx - width / 2.0) < 80 && my >= buttonY(i) && my < buttonY(i) + 20;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF070B14, 0xFF0B2A2C);
        double t = System.currentTimeMillis() / 1000.0;
        // Two slow aurora ribbons behind drifting shards, echoing the logo's cyan, green and violet.
        for (int x = 0; x < width; x += 3) {
            int a = (int) (height * 0.28 + Math.sin(x * 0.012 + t * 0.5) * 24);
            int b = (int) (height * 0.42 + Math.sin(x * 0.017 - t * 0.35) * 30);
            g.fillGradient(x, a, x + 3, a + 60, 0x3022E4FF, 0x0022E4FF);
            g.fillGradient(x, b, x + 3, b + 70, 0x282EF2A0, 0x002EF2A0);
        }
        int[] colors = {Render.CYAN, Render.EMERALD, 0xFFA78BFA};
        for (int i = 0; i < 70; i++) {
            int x = (int) ((i * 97.3 + t * (4 + i % 5)) % width);
            int y = (int) (height - (i * 53.7 + t * (8 + i % 7)) % height);
            int alpha = 60 + (int) (60 * Math.sin(t * 2 + i));
            g.fill(x, y, x + 1 + i % 2, y + 3 + i % 4, alpha << 24 | (colors[i % 3] & 0xFFFFFF));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        long now = System.nanoTime();
        float step = 1 - (float) Math.exp(-(now - last) / 1e9 * 14);
        last = now;

        int size = Math.max(32, Math.min(80, height / 2 - 80));
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, width / 2 - size / 2, height / 2 - 58 - size, 0, 0, size, size, size, size);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f - 52);
        g.pose().scale(2.5f, 2.5f);
        g.drawCenteredString(font, "YTON CLIENT", 0, 0, Render.mix(Render.CYAN, Render.EMERALD,
                (float) (Math.sin(System.currentTimeMillis() / 700.0) + 1) / 2));
        g.pose().popMatrix();

        for (int i = 0; i < BUTTONS.length; i++) {
            hover[i] += ((over(mx, my, i) ? 1 : 0) - hover[i]) * step;
            int grow = (int) (8 * hover[i]), x = width / 2 - 80 - grow, y = buttonY(i);
            if (hover[i] > 0.05f) Render.glow(g, x, y, 160 + grow * 2, 20, 10, hover[i]);
            Render.round(g, x, y, 160 + grow * 2, 20, 10, Render.mix(0x90202C3A, 0xE0136F70, hover[i]));
            g.drawCenteredString(font, BUTTONS[i], width / 2, y + 6, 0xFFFFFFFF);
        }
        g.drawString(font, minecraft.getFps() + " FPS, Minecraft 1.21.11", 6, height - 12, 0xFF8FA6B8);
        String user = minecraft.getUser().getName();
        g.drawString(font, user, width - font.width(user) - 6, 6, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        for (int i = 0; i < BUTTONS.length; i++) {
            if (!over(e.x(), e.y(), i)) continue;
            switch (i) {
                case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
                case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
                case 2 -> minecraft.setScreen(new ClickGuiScreen());
                case 3 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                default -> minecraft.stop();
            }
            return true;
        }
        return false;
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
}
