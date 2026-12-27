package bleh.nucleus.client.commands;

import bleh.nucleus.client.FoundCrystals;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public class CrystalsCommands {
    private CrystalsCommands(){}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        return ClientCommands.literal("getcrystalstate").executes(context -> {

            context.getSource().sendFeedback(Component.literal(FoundCrystals.Found().toString()));

            return Command.SINGLE_SUCCESS;
        });
    }
}