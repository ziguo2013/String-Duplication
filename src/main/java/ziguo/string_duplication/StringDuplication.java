package ziguo.string_duplication;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StringDuplication implements ModInitializer {
	public static final String MOD_ID = "string-duplication";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static boolean enabled = true;

	@Override
	public void onInitialize() {
		LOGGER.info("String Duplication mod loaded!");
		LOGGER.info("String duplication (MC-270548): {}", enabled);

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			registerCommand(dispatcher);
		});
	}

	private static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
			Commands.literal("StringDuplication")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.literal("true").executes(ctx -> {
					enabled = true;
					ctx.getSource().sendSuccess(() -> Component.literal("String duplication enabled"), true);
					return 1;
				}))
				.then(Commands.literal("false").executes(ctx -> {
					enabled = false;
					ctx.getSource().sendSuccess(() -> Component.literal("String duplication disabled"), true);
					return 1;
				}))
		);
	}
}
