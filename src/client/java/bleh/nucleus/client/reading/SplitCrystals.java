package bleh.nucleus.client.reading;


import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;


public class SplitCrystals {
    private SplitCrystals(){}

    private static String previousMessage = "";

    private static String sapphireSplit = "--:--.---";
    private static String jadeSplit = "--:--.---";
    private static String topazSplit = "--:--.---";
    private static String amberSplit = "--:--.---";
    private static String amethystSplit = "--:--.---";


    private static final List<String> SPLIT_ORDER = new ArrayList<>();

    public static void recordSplit(String crystalName){
        if (!SPLIT_ORDER.contains(crystalName)){
            SPLIT_ORDER.add(crystalName);
        }
    }

    public static int getSplitIndex(String crystalName){
        int index = SPLIT_ORDER.indexOf(crystalName);
        return index == -1 ? Integer.MAX_VALUE : index;
    }

    public static void reset() {
        previousMessage = "";
        SPLIT_ORDER.clear();
        sapphireSplit = "00:00.000";
        jadeSplit = "00:00.000";
        topazSplit = "00:00.000";
        amberSplit = "00:00.000";
        amethystSplit = "00:00.000";
    }

    public static void register(){

        ClientReceiveMessageEvents.GAME.register((Component message,boolean overlay) -> {
            if (overlay){
                return;
            }

            if (!StartRun.isReady()){
                return;
            }
            String current = message.getString().replaceAll("§.", "").trim();


            if (current.isEmpty()) {
                return;
            }

            if (current.contains("✦ CRYSTAL FOUND") || previousMessage.contains("✦ CRYSTAL FOUND")) {
                switch (current) {
                    case String s when s.contains("Sapphire Crystal") -> {
                        sapphireSplit = NucleusRunnerClient.TIMER.formatted();
                        recordSplit("Sapphire");
                        previousMessage = "";
                    }
                    case String s when s.contains("Topaz Crystal") -> {
                        topazSplit = NucleusRunnerClient.TIMER.formatted();
                        recordSplit("Topaz");
                        previousMessage = "";
                    }
                    case String s when s.contains("Amethyst Crystal") -> {
                        amethystSplit = NucleusRunnerClient.TIMER.formatted();
                        recordSplit("Amethyst");
                        previousMessage = "";
                    }
                    case String s when s.contains("Jade Crystal") -> {
                        jadeSplit = NucleusRunnerClient.TIMER.formatted();
                        recordSplit("Jade");
                        previousMessage = "";
                    }
                    case String s when s.contains("Amber Crystal") -> {
                        amberSplit = NucleusRunnerClient.TIMER.formatted();
                        recordSplit("Amber");
                        previousMessage = "";
                    }
                    default -> {
                        previousMessage = current;
                    }
                }
                return;
            }
            previousMessage = current;
        });
    }

    public static String getSapphireSplit() {
        return sapphireSplit;
    }

    public static String getJadeSplit() {
        return jadeSplit;
    }

    public static String getTopazSplit() {
        return topazSplit;
    }

    public static String getAmberSplit() {
        return amberSplit;
    }

    public static String getAmethystSplit() {
        return amethystSplit;
    }

}
