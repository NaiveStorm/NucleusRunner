package bleh.nucleus.client;


import bleh.nucleus.client.reading.ReadTab;

import java.util.List;

public class FoundCrystals {
    private FoundCrystals() {}

    public static List<Integer> Found() {

        int jade = 0;
        int amber = 0;
        int amethyst = 0;
        int sapphire = 0;
        int topaz = 0;

        List<String> tablist = ReadTab.readTabLines();


        boolean inCrystalsSection = false;
        for (String rawLine : tablist) {
            String line = rawLine.trim();

            if (line.equals("Crystals:")) {
                inCrystalsSection = true;
                continue;
            }

            if (inCrystalsSection) {
                if (line.isEmpty() || line.equals("Commissions:")) {
                    break;
                }



                int status = parseStatus(line);
                if (line.startsWith("Jade:")) {
                    jade = status;
                } else if (line.startsWith("Amber:")) {
                    amber = status;
                } else if (line.startsWith("Amethyst:")) {
                    amethyst = status;
                } else if (line.startsWith("Sapphire:")) {
                    sapphire = status;
                } else if (line.startsWith("Topaz:")) {
                    topaz = status;
                }
            }
        }

        return List.of(jade,amber,amethyst,sapphire,topaz);
    }

    private static int parseStatus(String line) {
        if (line.contains("✖ Not Placed")) {
            return 1;
        } else if (line.contains("✔ Placed")) {
            return 2;
        }
        return 0;
    }
}
