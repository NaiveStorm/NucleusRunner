package bleh.nucleus.client.reading;

import bleh.nucleus.client.NucleusRunnerClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public final class  BalTracker {
    private static MagmaCube trackedBal = null;
    private static int maxSeenSize = 0;
    private static int shrinkTicks = 0;
    private static boolean deathTriggered = false;
    private static boolean warningEnabled = true;

    private static final double SEARCH_RADIUS = 40.0;
    private static final int MIN_BAL_SIZE = 10;
    private static final int SHRINK_CONFIRM_TICKS = 3;

    private BalTracker() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                reset();
                return;
            }
            if (warningEnabled){
                balRespawning();
            }
            if (trackedBal == null || trackedBal.isRemoved()) {
                AABB box = client.player.getBoundingBox().inflate(SEARCH_RADIUS);
                List<MagmaCube> cubes = client.level.getEntitiesOfClass(
                        MagmaCube.class,
                        box,
                        c -> c.getSize() >= MIN_BAL_SIZE
                );

                trackedBal = cubes.stream()
                        .max(Comparator.comparingInt(MagmaCube::getSize))
                        .orElse(null);

                if (trackedBal != null) {
                    maxSeenSize = trackedBal.getSize();
                    shrinkTicks = 0;
                    deathTriggered = false;
                }
                return;
            }

            int currentSize = trackedBal.getSize();

            if (deathTriggered) {
                // Re-arm when Bal grows back up for the next fight
                if (currentSize >= MIN_BAL_SIZE && currentSize > maxSeenSize) {
                    maxSeenSize = currentSize;
                    shrinkTicks = 0;
                    deathTriggered = false;
                    IO.println("Bal respawned (size=" + currentSize + "), tracker re-armed!");
                } else if (currentSize < maxSeenSize) {
                    // Track the lowest size reached during the shrink animation
                    maxSeenSize = currentSize;
                }
                return;
            }
            if (currentSize > maxSeenSize) {
                maxSeenSize = currentSize;
                shrinkTicks = 0;
            } else if (currentSize < maxSeenSize) {
                shrinkTicks++;
                if (shrinkTicks >= SHRINK_CONFIRM_TICKS) {
                    deathTriggered = true;
                    onBalDefeated();
                }
            }
        });
    }

    private static void onBalDefeated() {
        IO.println("Bal is shrinking (defeated)!");
        NucleusRunnerClient.BALTIMER.reset();
        NucleusRunnerClient.BALTIMER.start();
    }

    private static void reset() {
        trackedBal = null;
        maxSeenSize = 0;
        shrinkTicks = 0;
        deathTriggered = false;
    }

    public static void showTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        client.gui.hud.setTimes(fadeIn, stay, fadeOut);
        client.gui.hud.setTitle(Component.literal(title).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        client.gui.hud.setSubtitle(Component.literal(subtitle).withStyle(ChatFormatting.YELLOW));
    }
    public static void playDingSound(float pitch) {
        Minecraft client = Minecraft.getInstance();
        client.getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.ARROW_HIT_PLAYER, pitch)
        );
    }

    private static boolean balAlerted = false;

    public static void balRespawning() {
        String time = NucleusRunnerClient.BALTIMER.formatted();

        if (time.contains("0:10")) {
            if (!balAlerted) {
                balAlerted = true;
                showTitle("BAL RESPAWNING", "10 seconds", 0, 40, 4);
                playDingSound(1.0F);
            }
        } else {
            balAlerted = false;
        }
    }

    public static boolean getWarningEnabled(){
        return warningEnabled;
    }

    public static void setWarningEnabled(boolean state){
        warningEnabled = state;
    }
}