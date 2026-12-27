package bleh.nucleus.client.commands;

import bleh.nucleus.client.HudOverlay;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class RenderCommands {
    private RenderCommands(){}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        return ClientCommands.literal("RenderSquare").executes(context -> {
            HudOverlay.RenderSquareThing();

            return Command.SINGLE_SUCCESS;
        });
    }
}
