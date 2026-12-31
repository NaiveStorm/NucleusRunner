package bleh.nucleus.client.commands;

import bleh.nucleus.client.SettingsScreen;
import bleh.nucleus.client.hudstuff.HudOverlay;
import bleh.nucleus.client.reading.BalTracker;
import bleh.nucleus.client.reading.StartRun;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

public class DebugCommands {
    private DebugCommands(){}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        return ClientCommands.literal("settings").executes(context -> {
                Minecraft client = Minecraft.getInstance();
                client.execute(() -> {
                    client.setScreenAndShow(new SettingsScreen(null));
                });
            return Command.SINGLE_SUCCESS;
        });
    }
}
