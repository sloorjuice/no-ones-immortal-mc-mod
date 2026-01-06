package sloor.noimmortality.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import sloor.noimmortality.NoOnesImmortal;
import sloor.noimmortality.network.SyncLivesPayload;

public class NoOnesImmortalClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NoOnesImmortal.LOGGER.info("No One's Immortal client initializing!");

        // Register HUD renderer
        LivesHudRenderer.register();

        // Register packet receiver for lives updates
        ClientPlayNetworking.registerGlobalReceiver(
                SyncLivesPayload.ID,
                (payload, context) -> {
                    // Update the cached lives on the client
                    LivesHudRenderer.updateLives(payload.lives());
                }
        );
    }
}