package bleh.nucleus.client.reading;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ReadScoreboard {
    private ReadScoreboard() {}

    public static List<String> getSidebarLines() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return List.of();
        }

        Scoreboard scoreboard = client.level.getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            return List.of();
        }

        // Copy and sort entries highest-to-lowest
        List<PlayerScoreEntry> entries = new ArrayList<>(scoreboard.listPlayerScores(objective));
        entries.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed());

        List<String> lines = new ArrayList<>();
        for (PlayerScoreEntry entry : entries) {
            if (entry.isHidden()) {
                continue;
            }

            PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
            Component formatted = PlayerTeam.formatNameForTeam(team, Component.literal(entry.owner()));

            String clean = formatted.getString().replaceAll("§.", "").trim();
            if (!clean.isEmpty()) {
                lines.add(clean);
            }
        }

        return lines;
    }

    public static String getSidebarTitle() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return "";
        }

        Objective objective = client.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) {
            return "";
        }

        return objective.getDisplayName().getString().replaceAll("§.", "").trim();
    }
}