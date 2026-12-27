package bleh.nucleus.client.reading;


import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;


public class SplitCrystals {
    private SplitCrystals(){}

    private static String previousMessage = "";

    private static String sapphireSplit = "";
    private static String jadeSplit = "";
    private static String topazSplit = "";
    private static String amberSplit = "";
    private static String amethystSplit = "";


    public static void register(){

        ClientReceiveMessageEvents.GAME.register((Component message,boolean overlay) -> {
            if (overlay){
                return;
            }
            String current = message.getString().replaceAll("§.", "").trim();


            if (current.isEmpty()) {
                return;
            }

            if (current.contains("✦ CRYSTAL FOUND") || previousMessage.contains("✦ CRYSTAL FOUND")) {
                switch (current) {
                    case String s when s.contains("Sapphire Crystal") -> {
                        IO.println("ncr sapphire crystal found");
                        sapphireSplit = NucleusRunnerClient.TIMER.formatted();
                        previousMessage = "";
                    }
                    case String s when s.contains("Topaz Crystal") -> {
                        IO.println("ncr topaz crystal found");
                        topazSplit = NucleusRunnerClient.TIMER.formatted();
                        previousMessage = "";
                    }
                    case String s when s.contains("Amethyst Crystal") -> {
                        IO.println("ncr amethyst crystal found");
                        amethystSplit = NucleusRunnerClient.TIMER.formatted();
                        previousMessage = "";
                    }
                    case String s when s.contains("Jade Crystal") -> {
                        IO.println("ncr jade crystal found");
                        jadeSplit = NucleusRunnerClient.TIMER.formatted();
                        previousMessage = "";
                    }
                    case String s when s.contains("Amber Crystal") -> {
                        IO.println("ncr amber crystal found");
                        amberSplit = NucleusRunnerClient.TIMER.formatted();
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

    public static void setSapphireSplit(String sapphireSplit) {
        SplitCrystals.sapphireSplit = sapphireSplit;
    }

    public static String getJadeSplit() {
        return jadeSplit;
    }

    public static void setJadeSplit(String jadeSplit) {
        SplitCrystals.jadeSplit = jadeSplit;
    }

    public static String getTopazSplit() {
        return topazSplit;
    }

    public static void setTopazSplit(String topazSplit) {
        SplitCrystals.topazSplit = topazSplit;
    }

    public static String getAmberSplit() {
        return amberSplit;
    }

    public static void setAmberSplit(String amberSplit) {
        SplitCrystals.amberSplit = amberSplit;
    }

    public static String getAmethystSplit() {
        return amethystSplit;
    }

    public static void setAmethystSplit(String amethystSplit) {
        SplitCrystals.amethystSplit = amethystSplit;
    }
}
