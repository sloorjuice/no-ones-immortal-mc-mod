package sloor.noimmortality;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import sloor.noimmortality.config.ModConfig;
import sloor.noimmortality.state.PlayerLivesState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoOnesImmortal implements ModInitializer {
	public static final String MOD_ID = "no-ones-immortal";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	
	// Load the config (this happens once at startup)
	public static final ModConfig CONFIG = ModConfig.load();

	@Override
	public void onInitialize() {
		LOGGER.info("No One's Immortal is initializing with {} max lives!", CONFIG.maxLives);

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (entity instanceof ServerPlayerEntity player) {
				PlayerLivesState serverState = PlayerLivesState.getServerState(player.getServer());

				// Get current lives or initialize if first time (using config value!)
				int currentLives = serverState.playerLives.getOrDefault(player.getUuid(), CONFIG.maxLives);
				currentLives--;

				serverState.playerLives.put(player.getUuid(), currentLives);
				serverState.markDirty();

				if (currentLives <= 0) {
					// Send the configured out-of-lives message
					if (CONFIG.enableDeathMessages) {
						player.sendMessage(Text.literal(CONFIG.outOfLivesMessage), false);
					}
					player.changeGameMode(GameMode.SPECTATOR);
				} else {
					// Send the configured lost-life message with remaining lives
					if (CONFIG.enableDeathMessages) {
						String message = CONFIG.lostLifeMessage.replace("%lives%", String.valueOf(currentLives));
						player.sendMessage(Text.literal(message), false);
					}
				}
			}
		});
	}
}