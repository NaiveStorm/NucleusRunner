package bleh.nucleus.client.commands;

import bleh.nucleus.client.reading.ReadTab;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class MockCommands {
    private MockCommands() {}

    private static final List<String> CRYSTAL_NAMES =
            List.of("Jade", "Amber", "Amethyst", "Sapphire", "Topaz");

    private static final SuggestionProvider<FabricClientCommandSource> CRYSTAL_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(CRYSTAL_NAMES, builder);

    public static LiteralArgumentBuilder<FabricClientCommandSource> build() {
        return ClientCommands.literal("mock")
                // /ncr mock (toggles on/off)
                .executes(context -> {
                    ReadTab.USE_MOCK_TAB = !ReadTab.USE_MOCK_TAB;
                    String state = ReadTab.USE_MOCK_TAB ? "ON" : "OFF";
                    context.getSource().sendFeedback(Component.literal("Mock tab: " + state));
                    return Command.SINGLE_SUCCESS;
                })
                // /ncr mock set <crystal> <0-2>
                .then(ClientCommands.literal("set")
                        .then(ClientCommands.argument("crystal", StringArgumentType.word())
                                .suggests(CRYSTAL_SUGGESTIONS)
                                .then(ClientCommands.argument("status", IntegerArgumentType.integer(0, 2))
                                        .executes(context -> {
                                            String crystal = StringArgumentType.getString(context, "crystal");
                                            int status = IntegerArgumentType.getInteger(context, "status");

                                            if (!ReadTab.isValidCrystal(crystal)) {
                                                context.getSource().sendError(
                                                        Component.literal("Unknown crystal: " + crystal)
                                                );
                                                return 0;
                                            }

                                            ReadTab.setMockCrystal(crystal, status);
                                            context.getSource().sendFeedback(
                                                    Component.literal("Mock " + crystal + " set to " + status)
                                            );
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                // /ncr mock all <0-2>
                .then(ClientCommands.literal("all")
                        .then(ClientCommands.argument("status", IntegerArgumentType.integer(0, 2))
                                .executes(context -> {
                                    int status = IntegerArgumentType.getInteger(context, "status");
                                    ReadTab.setAllMockCrystals(status);
                                    context.getSource().sendFeedback(
                                            Component.literal("All mock crystals set to " + status)
                                    );
                                    return Command.SINGLE_SUCCESS;
                                })));
    }
}