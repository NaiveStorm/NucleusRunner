package bleh.nucleus.client;


import bleh.nucleus.client.reading.SplitCrystals;
import bleh.nucleus.client.timers.CountDownTimer;
import bleh.nucleus.client.timers.RunTimer;
import net.fabricmc.api.ClientModInitializer;
import bleh.nucleus.client.commands.NucleusCommands;

import java.time.Duration;

public class NucleusRunnerClient implements ClientModInitializer {

	public static final RunTimer TIMER = new RunTimer();
	public static final CountDownTimer BALTIMER = new CountDownTimer(Duration.ofMinutes(1));

	@Override
	public void onInitializeClient() {
		NucleusCommands.register();
		SplitCrystals.register();
	}
}