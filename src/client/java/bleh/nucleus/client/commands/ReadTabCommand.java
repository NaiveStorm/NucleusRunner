package bleh.nucleus.client.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import bleh.nucleus.client.reading.ReadTab;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;



public class ReadTabCommand {
    private ReadTabCommand() {}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
            return ClientCommands.literal("readtab").executes(context -> {
            Minecraft instance = Minecraft.getInstance();
            IO.println(ReadTab.readTabLines());
            context.getSource().sendFeedback(Component.literal("Check Logs"));
            return Command.SINGLE_SUCCESS;
        });
    }
}
