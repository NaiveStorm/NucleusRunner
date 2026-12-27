package bleh.nucleus.client.reading;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReadTab {
    public static boolean USE_MOCK_TAB = false;

    private static final Map<String, Integer> MOCK_CRYSTALS = new LinkedHashMap<>(Map.of(
            "Jade", 0,
            "Amber", 0,
            "Amethyst", 0,
            "Sapphire", 0,
            "Topaz", 0
    ));

    public static void setMockCrystal(String name, int status) {
        // Match case-insensitively so "jade" and "Jade" both work
        for (String key : MOCK_CRYSTALS.keySet()) {
            if (key.equalsIgnoreCase(name)) {
                MOCK_CRYSTALS.put(key, status);
                return;
            }
        }
    }

    public static void setAllMockCrystals(int status) {
        MOCK_CRYSTALS.replaceAll((k, v) -> status);
    }

    public static boolean isValidCrystal(String name) {
        return MOCK_CRYSTALS.keySet().stream().anyMatch(k -> k.equalsIgnoreCase(name));
    }

    public static List<String> readTabLines() {
        if (USE_MOCK_TAB) {
            return List.of(
                    "Info",
                    "Crystals:",
                    " Jade: " + statusToText(MOCK_CRYSTALS.get("Jade")),
                    " Amber: " + statusToText(MOCK_CRYSTALS.get("Amber")),
                    " Amethyst: " + statusToText(MOCK_CRYSTALS.get("Amethyst")),
                    " Sapphire: " + statusToText(MOCK_CRYSTALS.get("Sapphire")),
                    " Topaz: " + statusToText(MOCK_CRYSTALS.get("Topaz")),
                    "",
                    "Commissions:"
            );
        }

        // ... your existing real tab-reading code ...
        return List.of();
    }

    private static String statusToText(int status) {
        return switch (status) {
            case 1 -> "✖ Not Placed";
            case 2 -> "✔ Placed";
            default -> "✖ Not Found";
        };
    }
}