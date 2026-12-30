package bleh.nucleus.client.reading;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RngMeterTracker {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("nucleusrunner_rng.json");

    // Matches lines like "12,000 / 1,000,000" or "Stored XP: 12,000/1,000,000"
    private static final Pattern XP_PATTERN = Pattern.compile("([\\d,]+)\\s*/\\s*([\\d,]+)");

    public static class RngData {
        public long storedXp = 0;
        public long requiredXp = 0;
        public String selectedDrop = "None";
        public int runs = 0;
    }

    public static RngData data = new RngData();
    private static boolean syncedThisOpen = false;

    private RngMeterTracker() {}

    public static void register() {
        load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!(client.gui.screen() instanceof AbstractContainerScreen<?> container)) {
                syncedThisOpen = false;
                return;
            }

            // Reset flag when closing/switching menus, and only scan once per open
            if (syncedThisOpen) {
                return;
            }

            String title = container.getTitle().getString().replaceAll("§.", "").trim();
            if (!title.toLowerCase().contains("crystal nucleus")) {
                return;
            }

            if (scanContainer(container)) {
                syncedThisOpen = true;
                save();
                IO.println("[NucleusRunner] Synced RNG Meter: "
                        + data.storedXp + " / " + data.requiredXp
                        + " (" + data.selectedDrop + ")");
            }
        });
    }

    private static boolean scanContainer(AbstractContainerScreen<?> container) {
        boolean updated = false;

        for (Slot slot : container.getMenu().slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) {
                continue;
            }

            ItemLore lore = stack.get(DataComponents.LORE);
            if (lore == null) {
                continue;
            }

            String itemName = stack.getHoverName().getString().replaceAll("§.", "").trim();
            boolean isSelected = false;
            Long foundStored = null;
            Long foundRequired = null;

            for (Component line : lore.lines()) {
                String clean = line.getString().replaceAll("§.", "").trim();

                // Detect the currently selected drop item
                if (clean.equalsIgnoreCase("SELECTED")) {
                    isSelected = true;
                }

                // Parse "stored / required" XP numbers
                Matcher matcher = XP_PATTERN.matcher(clean);
                if (matcher.find()) {
                    try {
                        foundStored = Long.parseLong(matcher.group(1).replace(",", ""));
                        foundRequired = Long.parseLong(matcher.group(2).replace(",", ""));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            if (isSelected && foundStored != null && foundRequired != null) {
                data.selectedDrop = itemName;
                data.storedXp = foundStored;
                data.requiredXp = foundRequired;
                updated = true;
                break;
            }
        }

        return updated;
    }

    public static void addRun(long xpGain) {
        data.runs++;
        data.storedXp += xpGain;
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[NucleusRunner] Failed to save RNG config: " + e.getMessage());
        }
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try {
            String json = Files.readString(CONFIG_PATH);
            RngData loaded = GSON.fromJson(json, RngData.class);
            if (loaded != null) {
                data = loaded;
            }
        } catch (Exception e) {
            System.err.println("[NucleusRunner] Failed to load RNG config: " + e.getMessage());
        }
    }
}