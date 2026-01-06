package sloor.noimmortality;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.GameMode;
import sloor.noimmortality.config.ModConfig;
import sloor.noimmortality.network.SyncLivesPayload;
import sloor.noimmortality.state.PlayerLivesState;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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

		// Register the packet type
		PayloadTypeRegistry.playS2C().register(SyncLivesPayload.ID, SyncLivesPayload.CODEC);

		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (entity instanceof ServerPlayerEntity player) {
				PlayerLivesState serverState = PlayerLivesState.getServerState(player.getServer());
				int currentLives = serverState.playerLives.getOrDefault(player.getUuid(), CONFIG.maxLives);
				currentLives--;

				serverState.playerLives.put(player.getUuid(), currentLives);
				serverState.markDirty();

				// Send updated lives to client
				ServerPlayNetworking.send(player, new SyncLivesPayload(currentLives));

				if (currentLives <= 0) {
					if (CONFIG.enableDeathMessages) {
						player.sendMessage(Text.literal(CONFIG.outOfLivesMessage), false);
					}
					player.changeGameMode(GameMode.SPECTATOR);
				} else {
					if (CONFIG.enableDeathMessages) {
						String message = CONFIG.lostLifeMessage.replace("%lives%", String.valueOf(currentLives));
						player.sendMessage(Text.literal(message), false);
					}
				}
			}
		});

		// Send lives when player joins
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			PlayerLivesState serverState = PlayerLivesState.getServerState(server);
			int lives = serverState.playerLives.getOrDefault(player.getUuid(), CONFIG.maxLives);
			ServerPlayNetworking.send(player, new SyncLivesPayload(lives));
		});
	}
}