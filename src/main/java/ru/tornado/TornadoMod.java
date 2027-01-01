package ru.tornado;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class TornadoMod implements ModInitializer {
	public static final String ID = "tornado";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	@Override
	public void onInitialize() {
		Content.register();
		ServerTickEvents.END_SERVER_TICK.register(Tornadoes::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> Tornadoes.clear());

		// /tornado 1..3 - вызвать торнадо для проверки
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
				Commands.literal("tornado")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("power", IntegerArgumentType.integer(1, 3)).executes(context -> {
							var player = context.getSource().getPlayerOrException();
							Tornadoes.spawn(player.level(), player.getX() + 20, player.getZ(), IntegerArgumentType.getInteger(context, "power"));
							context.getSource().sendSystemMessage(Component.literal("Торнадо появилось в 20 блоках к востоку"));
							return 1;
						}))));
	}
}
