package com.example;

import com.example.tsunami.TsunamiManager;
import com.example.tsunami.commands.TsunamiCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "tsunamisurvival";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Inicializando Tsunami Survival Mod!");

		// Registrar comandos
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			TsunamiCommand.register(dispatcher);
		});

		// Registrar tick event para atualização da tsunami
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			TsunamiManager.getInstance().tick(server);
		});

		LOGGER.info("Tsunami Survival Mod carregado com sucesso!");
	}
}