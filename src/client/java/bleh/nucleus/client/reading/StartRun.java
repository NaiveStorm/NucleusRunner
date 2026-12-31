package bleh.nucleus.client.reading;

import bleh.nucleus.client.ModConfig;
import bleh.nucleus.client.NucleusRunnerClient;
import bleh.nucleus.client.hudstuff.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.List;

public class StartRun {
    private static boolean ready = false;
    private static boolean forceRender = ModConfig.data.forceRenderOutsideHollows;
    private static boolean wasInNucleus = false;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null || client.getConnection() == null) {
                wasInNucleus = false;
                HudOverlay.SPLITS_WIDGET.setEnabled(false);
                setReady(false);
                NucleusRunnerClient.TIMER.reset();
                return;
            }

            List<String> sidebar = ReadScoreboard.getSidebarLines();
            boolean inHollows = isInHollows(client);
            boolean inNucleus = containsLine(sidebar, "Crystal Nucleus");

            HudOverlay.SPLITS_WIDGET.setEnabled(inHollows || forceRender);

            if (inHollows && wasInNucleus && !inNucleus && !NucleusRunnerClient.TIMER.isRunning() && ready) {
                NucleusRunnerClient.TIMER.reset();
                NucleusRunnerClient.TIMER.start();
            }

            wasInNucleus = inNucleus;
        });
    }

    public static boolean isInHollows() {
        Minecraft client = Minecraft.getInstance();
        return client.getConnection() != null && isInHollows(client);
    }

    private static boolean isInHollows(Minecraft client) {
        for (PlayerInfo info : client.getConnection().getListedOnlinePlayers()) {
            Component displayName = info.getTabListDisplayName();
            if (displayName == null) {
                continue;
            }
            String clean = displayName.getString().replaceAll("§.", "").trim();
            if (clean.contains("Area: Crystal Hollows")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInNucleus() {
        return containsLine(ReadScoreboard.getSidebarLines(), "Crystal Nucleus");
    }

    private static boolean containsLine(List<String> lines, String target) {
        for (String line : lines) {
            if (line.contains(target)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isReady() {
        return ready;
    }

    public static void setReady(boolean readyParam) {
        ready = readyParam;
    }

    public static boolean getForceRender() {
        return forceRender;
    }

    public static void setForceRender(boolean force) {
        forceRender = force;
    }
}