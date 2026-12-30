package bleh.nucleus.client.reading;

import bleh.nucleus.NucleusRunner;
import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class StartRun {
    private static boolean ready = false;


    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isInHollows()){
                return;
            }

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
}
