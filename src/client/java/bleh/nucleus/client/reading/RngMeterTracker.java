package bleh.nucleus.client.reading;

import bleh.nucleus.client.ModConfig;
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
            ModConfig.CONFIG_DIR.resolve("rng.json");
    private static final Pattern STORED_XP_PATTERN =
            Pattern.compile("Stored Nucleus XP:\\s*([\\d,]+)");
    private static final Pattern XP_PATTERN =
            Pattern.compile("Nucleus XP:\\s*([\\d,]+)\\s*/\\s*([\\d,]+)");

    public static class RngData {
        public long storedXp = 0;
        public long requiredXp = 0;
        public String selectedDrop = "None";
        public int runs = 0;
    }

    public static RngData data = new RngData();
    private static boolean syncedThisOpen = false;

    private RngMeterTracker() {}

    private static AbstractContainerScreen<?> lastScreen = null;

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
        ItemStack slot4 = container.getMenu().getSlot(4).getItem();
        ItemLore lore4 = slot4.get(DataComponents.LORE);
        if (slot4.isEmpty() || lore4 == null || lore4.lines().isEmpty()) {
            return false; // Items haven't finished loading yet; try again next tick
        }

        // 1. Always read Stored Nucleus XP from Slot 4 (works even with no drop selected)
        Long storedFromSlot4 = null;
        for (Component line : lore4.lines()) {
            String clean = line.getString().replaceAll("§.", "").trim();
            Matcher m = STORED_XP_PATTERN.matcher(clean);
            if (m.find()) {
                storedFromSlot4 = Long.parseLong(m.group(1).replace(",", ""));
                break;
            }
        }

        // 2. Scan the drop slots (10 to 34) to find a selected drop, if any
        String foundDrop = "None";
        Long foundStored = storedFromSlot4;
        long foundRequired = 0;

        for (int index = 10; index <= 34; index++) {
            ItemStack stack = container.getMenu().getSlot(index).getItem();
            if (stack.isEmpty()) {
                continue;
            }

            ItemLore lore = stack.get(DataComponents.LORE);
            if (lore == null) {
                continue;
            }

            boolean isSelected = false;
            Long slotStored = null;
            Long slotRequired = null;

            for (Component line : lore.lines()) {
                String clean = line.getString().replaceAll("§.", "").trim();
                String lower = clean.toLowerCase();

                if (lower.equals("selected") || lower.contains("click to deselect")) {
                    isSelected = true;
                }

                Matcher matcher = XP_PATTERN.matcher(clean);
                if (matcher.find()) {
                    slotStored = Long.parseLong(matcher.group(1).replace(",", ""));
                    slotRequired = Long.parseLong(matcher.group(2).replace(",", ""));
                }
            }

            if (isSelected && slotRequired != null) {
                foundDrop = stack.getHoverName().getString().replaceAll("§.", "").trim();
                foundStored = (slotStored != null) ? slotStored : storedFromSlot4;
                foundRequired = slotRequired;
                break;
            }
        }

        if (foundStored == null) {
            return false;
        }

        data.selectedDrop = foundDrop;
        data.storedXp = foundStored;
        data.requiredXp = foundRequired;
        save();

        IO.println("[NucleusRunner] Synced RNG Meter: " + data.storedXp
                + (data.requiredXp > 0 ? " / " + data.requiredXp : "")
                + " (" + data.selectedDrop + ")");
        return true;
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