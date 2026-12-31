package bleh.nucleus.client.reading;

import bleh.nucleus.client.ModConfig;
import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public class FinishRun {
    private FinishRun() {}
    private static double daemonShardMult = ModConfig.data.daemonShardMult;

    public static String previousRun = "00:00.000";

    public static void register(){

        ClientReceiveMessageEvents.GAME.register((Component message, boolean overlay) -> {
            if (overlay){
                return;
            }
            String current = message.getString().replaceAll("§.", "").trim();


            if (current.isEmpty()) {
                return;
            }

            if (current.contains("CRYSTAL NUCLEUS LOOT BUNDLE")) {
                NucleusRunnerClient.TIMER.stop();

                long runMs = NucleusRunnerClient.TIMER.milis();
                String formatted = NucleusRunnerClient.TIMER.formatted();

                ModConfig.data.lastRunMs = runMs;
                previousRun = formatted;

                // Check and save Personal Best
                if (ModConfig.data.bestRunMs >= 0) {
                    ModConfig.data.lastDeltaMs = runMs - ModConfig.data.bestRunMs;
                    ModConfig.data.hasLastDelta = true;
                } else {
                    ModConfig.data.hasLastDelta = false;
                }

                if (ModConfig.data.bestRunMs < 0 || runMs < ModConfig.data.bestRunMs) {
                    ModConfig.data.bestRunMs = runMs;
                    ModConfig.data.bestRunFormatted = formatted;
                }
                ModConfig.save();

                // Apply Daemon Shard multiplier to RNG Meter XP
                long xpGain = Math.round(1000 * daemonShardMult);
                RngMeterTracker.addRun(xpGain);
            }


        });
    }


    public static void setDaemonShardMult(double daemonShardMult) {
        FinishRun.daemonShardMult = daemonShardMult;
    }
}
