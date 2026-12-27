// bleh.nucleus.client.commands.ClientCommands
package bleh.nucleus.client.commands;


import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public final class NucleusCommands {
    private NucleusCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root =
                    ClientCommands.literal("ncr")
                            .then(ReadTabCommand.build())
                            .then(RenderCommands.build())
                            .then(TimerCommands.build())
                            .then(CrystalsCommands.build())
                            .then(MockCommands.build());


            LiteralCommandNode<FabricClientCommandSource> ncrNode = dispatcher.register(root);
        });
    }
}
