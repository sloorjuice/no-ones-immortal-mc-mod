package sloor.noimmortality.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.util.Identifier;
import sloor.noimmortality.NoOnesImmortal;
import sloor.noimmortality.network.SyncLivesPayload;

public class NoOnesImmortalClient implements ClientModInitializer {
    public static final Identifier CUSTOM_HEART_TEXTURE = Identifier.of(NoOnesImmortal.MOD_ID, "textures/gui/heart.png");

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