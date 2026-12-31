package bleh.nucleus.client.commands;

import bleh.nucleus.client.hudstuff.HudOverlay;
import bleh.nucleus.client.reading.BalTracker;
import bleh.nucleus.client.reading.StartRun;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class DebugCommands {
    private DebugCommands(){}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        return ClientCommands.literal("balrespawning").executes(context -> {
            BalTracker.balRespawning();

            return Command.SINGLE_SUCCESS;
        }).then(ClientCommands.literal("hollowscheck").executes(context -> {
            IO.println(StartRun.isInHollows());
            return Command.SINGLE_SUCCESS;
        }));
    }
}
