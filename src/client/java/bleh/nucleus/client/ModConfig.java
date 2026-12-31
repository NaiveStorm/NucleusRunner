package bleh.nucleus.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Shared subfolder: .minecraft/config/nucleusrunner/
    public static final Path CONFIG_DIR =
            FabricLoader.getInstance().getConfigDir().resolve("nucleusrunner");
    private static final Path CONFIG_PATH = CONFIG_DIR.resolve("settings.json");

    public static class Data {
        public double daemonShardMult = 1.0;
        public long bestRunMs = -1;
        public String bestRunFormatted = "None";
        public long lastRunMs = -1;
        public long lastDeltaMs = 0;
        public boolean hasLastDelta = false;
        public boolean balWarningEnabled = true;
        public boolean forceRenderOutsideHollows = false;
    }


    public static Data data = new Data();

    private ModConfig() {}

    public static void ensureDir() {
        try {
            Files.createDirectories(CONFIG_DIR);
        } catch (IOException e) {
            System.err.println("[NucleusRunner] Failed to create config folder: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            ensureDir();
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[NucleusRunner] Failed to save settings: " + e.getMessage());
        }
    }

    public static void load() {
        ensureDir();
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try {
            String json = Files.readString(CONFIG_PATH);
            Data loaded = GSON.fromJson(json, Data.class);
            if (loaded != null) {
                data = loaded;
            }
        } catch (Exception e) {
            System.err.println("[NucleusRunner] Failed to load settings: " + e.getMessage());
        }
    }
}