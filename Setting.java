package com.ytonclient;

import com.google.gson.*;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }
    public abstract JsonElement save();
    public abstract void load(JsonElement e);
    public abstract String display();

    public static class BooleanSetting extends Setting {
        public boolean value;
        public BooleanSetting(String n, boolean v) { super(n); value = v; }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsBoolean(); }
        public String display() { return value ? "On" : "Off"; }
    }
    public static class NumberSetting extends Setting {
        public final double min, max, step;
        public double value;
        public NumberSetting(String n, double v, double min, double max, double step) {
            super(n); this.min = min; this.max = max; this.step = step; value = v;
        }
        public void set(double v) { value = Math.clamp(Math.round(v / step) * step, min, max); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { set(e.getAsDouble()); }
        public String display() { return String.format("%.2f", value); }
    }
    public static class ModeSetting extends Setting {
        private final String[] modes;
        private int index;
        public ModeSetting(String n, String... modes) { super(n); this.modes = modes; }
        public String get() { return modes[index]; }
        public void next() { index = (index + 1) % modes.length; }
        public JsonElement save() { return new JsonPrimitive(get()); }
        public void load(JsonElement e) {
            for (int i = 0; i < modes.length; i++) if (modes[i].equals(e.getAsString())) index = i;
        }
        public String display() { return get(); }
    }
    public static class ColorSetting extends Setting {
        private static final int[] PRESETS = {0xFFFFFFFF, 0xFF22E4FF, 0xFF2EF2A0, 0xFFA78BFA, 0xFFFF6B81, 0x9010161C};
        public int argb;
        public boolean chroma;
        public ColorSetting(String n, int argb) { super(n); this.argb = argb; }
        public int get() {
            if (!chroma) return argb;
            float hue = (System.currentTimeMillis() % 4000) / 4000f;
            return (argb & 0xFF000000) | (java.awt.Color.HSBtoRGB(hue, 0.7f, 1f) & 0xFFFFFF);
        }
        public void next() {
            int i = 0;
            while (i < PRESETS.length && PRESETS[i] != argb) i++;
            argb = PRESETS[(i + 1) % PRESETS.length];
        }
        public JsonElement save() {
            JsonObject o = new JsonObject();
            o.addProperty("argb", argb);
            o.addProperty("chroma", chroma);
            return o;
        }
        public void load(JsonElement e) {
            argb = e.getAsJsonObject().get("argb").getAsInt();
            chroma = e.getAsJsonObject().get("chroma").getAsBoolean();
        }
        public String display() { return chroma ? "Chroma" : String.format("#%08X", argb); }
    }
    public static class KeybindSetting extends Setting {
        public int key = -1;
        public KeybindSetting(String n) { super(n); }
        public JsonElement save() { return new JsonPrimitive(key); }
        public void load(JsonElement e) { key = e.getAsInt(); }
        public String display() {
            return key < 0 ? "None" : com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
        }
    }
}
