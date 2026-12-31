package bleh.nucleus.client.hudstuff;



import bleh.nucleus.client.NucleusRunnerClient;
import bleh.nucleus.client.reading.RngMeterTracker;
import bleh.nucleus.client.reading.SplitCrystals;
import bleh.nucleus.client.reading.FinishRun;
import bleh.nucleus.client.reading.StartRun;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


public class HudOverlay{

    public static boolean hudEnabled = true;

    public static final HudWidget SPLITS_WIDGET = new HudWidget("splits", 10, 10);

    private static final Identifier JADE_ICON = Identifier.fromNamespaceAndPath("nucleusrunner","textures/gui/jade_crystal.png");
    private static final Identifier AMBER_ICON = Identifier.fromNamespaceAndPath("nucleusrunner","textures/gui/amber_crystal.png");
    private static final Identifier AMETHYST_ICON = Identifier.fromNamespaceAndPath("nucleusrunner","textures/gui/amethyst_crystal.png");
    private static final Identifier SAPPHIRE_ICON = Identifier.fromNamespaceAndPath("nucleusrunner","textures/gui/sapphire_crystal.png");
    private static final Identifier TOPAZ_ICON = Identifier.fromNamespaceAndPath("nucleusrunner","textures/gui/topaz_crystal.png");

    public static final List<HudWidget> ALL_WIDGETS = List.of(SPLITS_WIDGET);
    private record HudRow(String name,Identifier icon, String text, int color) {}

    public static void registerHudOverlay() {

        // Attach our rendering code to before the chat hud layer. Our layer will render right before the chat. The API will take care of z spacing.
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
        if (!StartRun.isReady()) {
            SPLITS_WIDGET.addLine("IGT: " + NucleusRunnerClient.TIMER.formatted(),ARGB.opaque(0xFF0000));
        } else if (Objects.equals(NucleusRunnerClient.TIMER.formatted(),"00:00.000")){
            SPLITS_WIDGET.addLine("IGT: " + NucleusRunnerClient.TIMER.formatted(),ARGB.opaque(0x00FF00));
        } else {
            SPLITS_WIDGET.addLine("IGT: " + NucleusRunnerClient.TIMER.formatted());
        }
        if (Objects.equals(NucleusRunnerClient.BALTIMER.formatted(), "1:00.000")) {
            SPLITS_WIDGET.addLine("Bal: " + NucleusRunnerClient.BALTIMER.formatted());
        } else {
            SPLITS_WIDGET.addLine("Bal: " + NucleusRunnerClient.BALTIMER.formatted(), ARGB.opaque(0xFF4E01));
        }

        List<HudRow> rows = new ArrayList<>(List.of(
                (new HudRow("Amber",AMBER_ICON,"Amber: " + SplitCrystals.getAmberSplit(), ARGB.opaque(0xFFAA00))),
                (new HudRow("Jade",JADE_ICON, "Jade: " + SplitCrystals.getJadeSplit(), ARGB.opaque(0x7CC65F))),
                (new HudRow("Amethyst",AMETHYST_ICON, "Amethyst: " + SplitCrystals.getAmethystSplit(), ARGB.opaque(0xB38EF3))),
                (new HudRow("Sapphire",SAPPHIRE_ICON, "Sapphire: " + SplitCrystals.getSapphireSplit(), ARGB.opaque(0x6EE4F6))),
                (new HudRow("Topaz",TOPAZ_ICON, "Topaz: " + SplitCrystals.getTopazSplit() , ARGB.opaque(0xf2c705)))
        ));
        rows.sort(Comparator.comparingInt(row -> SplitCrystals.getSplitIndex(row.name)));

        for (HudRow row : rows){
            SPLITS_WIDGET.addLine(row.icon,row.text,row.color);
        }
        SPLITS_WIDGET.addLine("Previous: " + FinishRun.previousRun,ARGB.opaque(0xaaaaaa));

        SPLITS_WIDGET.addLine("Runs: " + RngMeterTracker.data.runs);
        long stored = RngMeterTracker.data.storedXp;
        long required = RngMeterTracker.data.requiredXp;
        String drop = RngMeterTracker.data.selectedDrop;

        if (required > 0) {
            double percent = (stored * 100.0) / required;
            String line = String.format("RNG (%s): %,d / %,d (%.1f%%)", drop, stored, required, percent);
            SPLITS_WIDGET.addLine(line, ARGB.opaque(0xFFAA00));
        } else {
            String line = String.format("RNG: %,d XP", stored);
            SPLITS_WIDGET.addLine(line, ARGB.opaque(0xAAAAAA));
        }

        SPLITS_WIDGET.addLine("PB:",ARGB.opaque(0x00FF00));

        SPLITS_WIDGET.render(graphics, client);
    }
}
