package bleh.nucleus.client.reading;

import bleh.nucleus.NucleusRunner;
import bleh.nucleus.client.NucleusRunnerClient;
import bleh.nucleus.client.hudstuff.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class StartRun {
    private static boolean ready = false;
    private static boolean forceRender = false;


    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isInHollows() && !forceRender){
                HudOverlay.SPLITS_WIDGET.setEnabled(false);
                return;
            }

            HudOverlay.SPLITS_WIDGET.setEnabled(true);
            if (!isInNucleus() && !NucleusRunnerClient.TIMER.isRunning() && ready){
                NucleusRunnerClient.TIMER.reset();
                NucleusRunnerClient.TIMER.start();
            }
        });
    }

    public static boolean isInNucleus(){
        for (String line : ReadScoreboard.getSidebarLines()){
            if (line.contains("Crystal Nucleus")){
                return true;
            }
        }
        return false;
    }

    public static boolean isInHollows(){
        for (String line : ReadScoreboard.getSidebarLines()){
            if(line.contains("Crystall Hollows")){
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
