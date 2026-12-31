package bleh.nucleus.client.reading;

import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public class FinishRun {
    private FinishRun() {}
    private static double daemonShardMult = 1.0;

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
                previousRun=NucleusRunnerClient.TIMER.formatted();
                RngMeterTracker.addRun((long) (1000*daemonShardMult));
            }


        });
    }


    public static void setDaemonShardMult(double daemonShardMult) {
        FinishRun.daemonShardMult = daemonShardMult;
    }
}
