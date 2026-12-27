package bleh.nucleus.client;


import bleh.nucleus.client.timers.RunTimer;
import net.fabricmc.api.ClientModInitializer;
import bleh.nucleus.client.commands.NucleusCommands;

public class NucleusRunnerClient implements ClientModInitializer {

	public static final RunTimer TIMER = new RunTimer();

	@Override
	public void onInitializeClient() {
		NucleusCommands.register();

	}
}