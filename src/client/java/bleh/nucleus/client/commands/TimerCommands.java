package bleh.nucleus.client.commands;

import bleh.nucleus.client.NucleusRunnerClient;
import bleh.nucleus.client.reading.SplitCrystals;
import bleh.nucleus.client.reading.FinishRun;
import bleh.nucleus.client.reading.StartRun;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

public class TimerCommands {
    private TimerCommands() {}

    public static LiteralArgumentBuilder<FabricClientCommandSource> build(){
        return ClientCommands.literal("timer")
                .executes(context -> {
                    String current = NucleusRunnerClient.TIMER.formatted();
                    context.getSource().sendFeedback(Component.literal("Timer: " + current));
                    return Command.SINGLE_SUCCESS;
                })
                .then(ClientCommands.literal("ready")
                        .executes(context -> {
                            StartRun.setReady(!StartRun.isReady());
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(ClientCommands.literal("start")
                        .executes(context -> {
                                    StartRun.setReady(true);
                                    NucleusRunnerClient.TIMER.start();
                                    return Command.SINGLE_SUCCESS;
                        }))
                .then(ClientCommands.literal("pause")
                        .executes(context -> {
                            NucleusRunnerClient.TIMER.stop();

                            return Command.SINGLE_SUCCESS;
                        }))
                .then(ClientCommands.literal("reset")
                        .executes(context -> {
                            NucleusRunnerClient.TIMER.reset();
                            SplitCrystals.reset();
                            return Command.SINGLE_SUCCESS;
                        }));
    }
}
