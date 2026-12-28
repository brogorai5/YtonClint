package com.ytonclient;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public final class Config {
    public static final String[] PROFILES = {"default", "pvp", "survival"};
    private static int current;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static String profile() { return PROFILES[current]; }
    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("ytonclient/" + profile() + ".json");
    }
    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            if (m instanceof Module.Hud h) { o.addProperty("x", h.x); o.addProperty("y", h.y); }
            for (Setting s : m.settings) o.add(s.name, s.save());
            root.add(m.name, o);
        }
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(root));
        } catch (Exception e) { System.err.println("YTON: could not save config: " + e); }
    }
    public static void load() {
        if (!Files.exists(file())) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Module m : ModuleManager.ALL) {
                JsonObject o = root.getAsJsonObject(m.name);
                if (o == null) continue;
                m.enabled = o.get("enabled").getAsBoolean();
                if (m instanceof Module.Hud h) { h.x = o.get("x").getAsInt(); h.y = o.get("y").getAsInt(); }
                for (Setting s : m.settings) if (o.has(s.name)) s.load(o.get(s.name));
            }
        } catch (Exception e) { System.err.println("YTON: could not load config: " + e); }
    }
    /** A profile with no file yet starts as a copy of the one you were on. */
    public static void nextProfile() {
        save();
        current = (current + 1) % PROFILES.length;
        load();
    }
}
