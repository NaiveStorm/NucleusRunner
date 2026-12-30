package bleh.nucleus.client.hudstuff;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("nucleusrunner_hud.json");

    private static final Type MAP_TYPE =
            new TypeToken<Map<String, WidgetData>>() {}.getType();

    private HudConfig() {}

    private static class WidgetData {
        int x;
        int y;
        float scale;

        WidgetData(int x, int y, float scale) {
            this.x = x;
            this.y = y;
            this.scale = scale;
        }
    }

    public static void save() {
        Map<String, WidgetData> data = new LinkedHashMap<>();
        for (HudWidget widget : HudOverlay.ALL_WIDGETS) {
            data.put(widget.name, new WidgetData(widget.x, widget.y, widget.scale));
        }

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[NucleusRunner] Failed to save HUD config: " + e.getMessage());
        }
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            // Create the file with default positions on first launch
            save();
            return;
        }

        try {
            String json = Files.readString(CONFIG_PATH);
            Map<String, WidgetData> data = GSON.fromJson(json, MAP_TYPE);
            if (data == null) {
                return;
            }

            for (HudWidget widget : HudOverlay.ALL_WIDGETS) {
                WidgetData saved = data.get(widget.name);
                if (saved != null) {
                    widget.x = saved.x;
                    widget.y = saved.y;
                    widget.scale = Math.max(0.5F, Math.min(3.0F, saved.scale));
                }
            }
        } catch (Exception e) {
            System.err.println("[NucleusRunner] Failed to load HUD config: " + e.getMessage());
        }
    }
}