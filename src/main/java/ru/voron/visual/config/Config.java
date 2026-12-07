package ru.voron.visual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import ru.voron.visual.module.Module;
import ru.voron.visual.setting.BoolSetting;
import ru.voron.visual.setting.ModeSetting;
import ru.voron.visual.setting.NumSetting;
import ru.voron.visual.setting.Setting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("voronvisual.json");
    }

    public static void save(List<Module> modules) {
        JsonObject root = new JsonObject();
        for (Module m : modules) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            for (Setting s : m.settings) {
                if (s instanceof BoolSetting b) o.addProperty(s.name, b.value);
                else if (s instanceof NumSetting n) o.addProperty(s.name, n.value);
                else if (s instanceof ModeSetting md) o.addProperty(s.name, md.index);
            }
            root.add(m.name, o);
        }
        try {
            Files.writeString(path(), GSON.toJson(root));
        } catch (IOException ignored) {}
    }

    public static void load(List<Module> modules) {
        Path p = path();
        if (!Files.exists(p)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : modules) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) {
                    boolean on = o.get("enabled").getAsBoolean();
                    m.setEnabled(on);
                    m.anim = on ? 1f : 0f;
                }
                for (Setting s : m.settings) {
                    if (!o.has(s.name)) continue;
                    if (s instanceof BoolSetting b) b.value = o.get(s.name).getAsBoolean();
                    else if (s instanceof NumSetting n) n.value = o.get(s.name).getAsDouble();
                    else if (s instanceof ModeSetting md) {
                        int i = o.get(s.name).getAsInt();
                        if (i >= 0 && i < md.modes.length) md.index = i;
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
