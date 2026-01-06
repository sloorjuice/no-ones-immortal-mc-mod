package sloor.noimmortality.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import sloor.noimmortality.NoOnesImmortal;

public class LivesHudRenderer {
    private static int cachedLives = -1;

    public static void register() {
        HudRenderCallback.EVENT.register(LivesHudRenderer::renderLivesHud);
    }

    public static void updateLives(int lives) {
        cachedLives = lives;
    }

    private static void renderLivesHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || cachedLives < 0) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (player.isSpectator() || player.isCreative()) {
            return;
        }

        int x = 10;
        int y = 10;

        String livesText = "Lives: " + cachedLives + "/" + NoOnesImmortal.CONFIG.maxLives;

        int color = getColorForLives(cachedLives, NoOnesImmortal.CONFIG.maxLives);

        context.drawTextWithShadow(
                client.textRenderer,
                livesText,
                x,
                y,
                color
        );

        drawHearts(context, x + client.textRenderer.getWidth(livesText) + 5, y, cachedLives);
    }

    private static int getColorForLives(int current, int max) {
        float ratio = (float) current / max;

        if (ratio <= 0.25f) {
            return 0xFF4444; // Red - critical
        } else if (ratio <= 0.5f) {
            return 0xFFAA44; // Orange - warning
        } else if (ratio <= 0.75f) {
            return 0xFFFF44; // Yellow - caution
        } else {
            return 0x55FF55; // Green - healthy
        }
    }

    private static void drawHearts(DrawContext context, int x, int y, int lives) {
        // Draw simple heart symbols
        for (int i = 0; i < Math.min(lives, 10); i++) {
            context.drawTextWithShadow(
                    MinecraftClient.getInstance().textRenderer,
                    "❤",
                    x + (i * 10),
                    y,
                    0xFF5555
            );
        }
    }
}