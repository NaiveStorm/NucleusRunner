package bleh.nucleus.client;

import bleh.nucleus.client.hudstuff.HudEditorScreen;
import bleh.nucleus.client.hudstuff.HudOverlay;
import bleh.nucleus.client.reading.BalTracker;
import bleh.nucleus.client.reading.FinishRun;
import bleh.nucleus.client.reading.RngMeterTracker;
import bleh.nucleus.client.reading.StartRun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private SettingsPanel panel;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Mod Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panel = new SettingsPanel(this::addRenderableWidget, this.font, 40, 40, 140, 120);

        panel.addButton("HUD Layout", "Edit HUD", () -> {
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> client.gui.setScreen(new HudEditorScreen()));
        });

        panel.addToggle("Show HUD", HudOverlay.hudEnabled, value -> {
            HudOverlay.hudEnabled = value;
        });

        panel.addToggle("Force HUD outside hollows",ModConfig.data.forceRenderOutsideHollows,value -> {
            ModConfig.data.forceRenderOutsideHollows = value;
            ModConfig.save();
        });

        panel.addNumberBox("Nucleus Runs", RngMeterTracker.data.runs, value -> {
            RngMeterTracker.data.runs = value;
            RngMeterTracker.save();
        });

        panel.addSlider("Daemon Shard Mult", 1.0, 1.10, ModConfig.data.daemonShardMult, value -> {
            // Round to 2 decimal places so it stays clean (1.00, 1.01, ..., 1.10)
            double rounded = Math.round(value * 100.0) / 100.0;
            FinishRun.setDaemonShardMult(rounded);
            ModConfig.data.daemonShardMult = rounded;
            ModConfig.save();
        });

        panel.addToggle("Warn bal respawn",ModConfig.data.balWarningEnabled,value -> {
            ModConfig.data.balWarningEnabled = value;
            ModConfig.save();
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        panel.renderLabels(graphics);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }
}