package bleh.nucleus.client.hudstuff;

import bleh.nucleus.client.ModConfig;
import bleh.nucleus.client.NucleusRunnerClient;
import bleh.nucleus.client.reading.FinishRun;
import bleh.nucleus.client.reading.RngMeterTracker;
import bleh.nucleus.client.reading.SplitCrystals;
import bleh.nucleus.client.reading.StartRun;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class HudOverlay {

    public static boolean hudEnabled = true;

    public static final HudWidget SPLITS_WIDGET = new HudWidget("splits", 10, 10);

    private static final Identifier JADE_ICON = Identifier.fromNamespaceAndPath("nucleusrunner", "textures/gui/jade_crystal.png");
    private static final Identifier AMBER_ICON = Identifier.fromNamespaceAndPath("nucleusrunner", "textures/gui/amber_crystal.png");
    private static final Identifier AMETHYST_ICON = Identifier.fromNamespaceAndPath("nucleusrunner", "textures/gui/amethyst_crystal.png");
    private static final Identifier SAPPHIRE_ICON = Identifier.fromNamespaceAndPath("nucleusrunner", "textures/gui/sapphire_crystal.png");
    private static final Identifier TOPAZ_ICON = Identifier.fromNamespaceAndPath("nucleusrunner", "textures/gui/topaz_crystal.png");

    public static final List<HudWidget> ALL_WIDGETS = List.of(SPLITS_WIDGET);

    private record HudRow(String name, Identifier icon, String label, String value, int color) {}

    public static void registerHudOverlay() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nucleusrunner", "hud_text"),
                HudOverlay::extract
        );
    }

    private static void extract(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (!hudEnabled) {
            return;
        }
        Minecraft client = Minecraft.getInstance();

        SPLITS_WIDGET.clear();

        // IGT row
        String igt = NucleusRunnerClient.TIMER.formatted();
        int igtColor;
        if (!StartRun.isReady()) {
            igtColor = ARGB.opaque(0xFF0000);
        } else if (Objects.equals(igt, "00:00.000")) {
            igtColor = ARGB.opaque(0x00FF00);
        } else {
            igtColor = ARGB.opaque(0xFFFFFF);
        }
        SPLITS_WIDGET.addSplitLine("IGT:", igt, igtColor, igtColor, null);

        // Bal row
        String balTime = NucleusRunnerClient.BALTIMER.formatted();
        int balColor = Objects.equals(balTime, "1:00.000")
                ? ARGB.opaque(0xFFFFFF)
                : ARGB.opaque(0xFF4E01);
        SPLITS_WIDGET.addSplitLine("Bal:", balTime, balColor, balColor, null);

        // Crystal split rows (sorted in completion order)
        List<HudRow> rows = new ArrayList<>(List.of(
                new HudRow("Amber", AMBER_ICON, "Amber:", SplitCrystals.getAmberSplit(), ARGB.opaque(0xFFAA00)),
                new HudRow("Jade", JADE_ICON, "Jade:", SplitCrystals.getJadeSplit(), ARGB.opaque(0x7CC65F)),
                new HudRow("Amethyst", AMETHYST_ICON, "Amethyst:", SplitCrystals.getAmethystSplit(), ARGB.opaque(0xB38EF3)),
                new HudRow("Sapphire", SAPPHIRE_ICON, "Sapphire:", SplitCrystals.getSapphireSplit(), ARGB.opaque(0x6EE4F6)),
                new HudRow("Topaz", TOPAZ_ICON, "Topaz:", SplitCrystals.getTopazSplit(), ARGB.opaque(0xF2C705))
        ));
        rows.sort(Comparator.comparingInt(row -> SplitCrystals.getSplitIndex(row.name())));

        for (HudRow row : rows) {
            SPLITS_WIDGET.addSplitLine(row.label(), row.value(), row.color(), row.color(), row.icon());
        }

        // Previous run row
        int prevColor = ARGB.opaque(0xAAAAAA);
        SPLITS_WIDGET.addSplitLine("Previous:", FinishRun.previousRun, prevColor, prevColor, null);

        // Personal Best row
        int pbColor = ARGB.opaque(0x00FF00);
        SPLITS_WIDGET.addSplitLine("PB:", ModConfig.data.bestRunFormatted, pbColor, pbColor, null);

        // Last run vs PB comparison row
        if (ModConfig.data.hasLastDelta) {
            long delta = ModConfig.data.lastDeltaMs;
            int deltaColor = delta <= 0 ? ARGB.opaque(0x55FF55) : ARGB.opaque(0xFF5555);
            SPLITS_WIDGET.addSplitLine("vs PB:", formatDelta(delta), ARGB.opaque(0xAAAAAA), deltaColor, null);
        }

        // Runs row
        SPLITS_WIDGET.addSplitLine("Runs:", String.valueOf(RngMeterTracker.data.runs));

        // RNG Meter row
        long stored = RngMeterTracker.data.storedXp;
        long required = RngMeterTracker.data.requiredXp;
        String drop = RngMeterTracker.data.selectedDrop;

        if (required > 0) {
            double percent = (stored * 100.0) / required;
            String value = String.format("%,d / %,d (%.1f%%)", stored, required, percent);
            int rngColor = ARGB.opaque(0xFFAA00);
            SPLITS_WIDGET.addSplitLine("RNG (" + drop + "):", value, rngColor, rngColor, null);
        } else {
            String value = String.format("%,d XP", stored);
            int rngColor = ARGB.opaque(0xAAAAAA);
            SPLITS_WIDGET.addSplitLine("RNG:", value, rngColor, rngColor, null);
        }

        SPLITS_WIDGET.render(graphics, client);
    }

    private static String formatDelta(long deltaMs) {
        String sign = deltaMs <= 0 ? "-" : "+";
        long abs = Math.abs(deltaMs);
        long minutes = abs / 60000;
        long seconds = (abs % 60000) / 1000;
        long millis = abs % 1000;
        return String.format("%s%d:%02d.%03d", sign, minutes, seconds, millis);
    }
}