package sloor.noimmortality.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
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
        if (!NoOnesImmortal.CONFIG.showLivesHud || client.player == null || cachedLives < 0) return;

        int lives = cachedLives;
        int[] position = calculateHudPosition(client);
        int startX = position[0];
        int y = position[1];

        if (NoOnesImmortal.CONFIG.hudHeartStyle.equals("SINGLE")) {
            // --- 1. SINGLE MODE ---
            // Draw ONE custom heart
            drawCustomHeart(context, startX, y);

            // Draw ONLY the number (e.g., "3") - we removed the "Lives: x/y" text here
            String livesText = String.valueOf(lives);
            int color = getColorForLives(lives, NoOnesImmortal.CONFIG.maxLives);
            context.drawTextWithShadow(client.textRenderer, livesText, startX + 12, y + 1, color);

        } else {
            // --- 2. MULTIPLE MODE ---
            // Draw "Lives: " label first
            context.drawTextWithShadow(client.textRenderer, "Lives: ", startX, y + 1, 0xFFFFFF);

            // Offset the hearts to the right of the text
            int labelWidth = client.textRenderer.getWidth("Lives: ");
            int heartStartX = startX + labelWidth;

            // Draw a row of custom texture hearts
            int heartsToDraw = Math.min(lives, 10); // Cap at 10 to prevent screen overflow
            for (int i = 0; i < heartsToDraw; i++) {
                drawCustomHeart(context, heartStartX + (i * 10), y);
            }
        }
    }

    /**
     * Helper to draw the heart correctly so it doesn't look cut off.
     */
    private static void drawCustomHeart(DrawContext context, int x, int y) {
        context.drawTexture(
                RenderLayer::getGuiTextured,
                NoOnesImmortalClient.CUSTOM_HEART_TEXTURE,
                x, y,
                0, 0,          // Position of the top-left corner of the image to start drawing (u, v)
                9, 9,          // How wide/tall to draw it ON SCREEN
                16, 16         // THE ACTUAL SIZE OF YOUR PNG FILE (width, height)
        );
    }

    private static int[] calculateHudPosition(MinecraftClient client) {
        int x = NoOnesImmortal.CONFIG.hudXPosition;
        int y = NoOnesImmortal.CONFIG.hudYPosition;

        // If using preset positions, override x and y
        String position = NoOnesImmortal.CONFIG.hudPosition;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        switch (position.toUpperCase()) {
            case "TOP_LEFT":
                x = 10;
                y = 10;
                break;
            case "TOP_RIGHT":
                x = screenWidth - 150; // Approximate width for text + hearts
                y = 10;
                break;
            case "BOTTOM_LEFT":
                x = 10;
                y = screenHeight - 20;
                break;
            case "BOTTOM_RIGHT":
                x = screenWidth - 150;
                y = screenHeight - 20;
                break;
            case "CUSTOM":
                // Use the hudXPosition and hudYPosition values
                break;
        }

        return new int[]{x, y};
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

    private static void drawHearts(DrawContext context, int startX, int y, int lives) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (NoOnesImmortal.CONFIG.hudHeartStyle.equals("SINGLE")) {
            // Single custom heart + number (clean modern style)
            context.drawTexture(
                    RenderLayer::getGuiTextured,         // Added this: the render layer provider
                    NoOnesImmortalClient.CUSTOM_HEART_TEXTURE,
                    startX,
                    y,
                    0f,   // u (now a float)
                    0f,   // v (now a float)
                    9,    // width
                    9,    // height
                    16,   // texture width
                    16    // texture height
            );

            // Lives count next to the heart
            String livesText = String.valueOf(lives);
            int textX = startX + 11; // spacing after heart
            int color = getColorForLives(lives, NoOnesImmortal.CONFIG.maxLives);

            context.drawTextWithShadow(
                    client.textRenderer,
                    livesText,
                    textX,
                    y + 1, // slight vertical centering
                    color
            );

        } else {
            // Fallback: old multiple emoji hearts (max 10 shown)
            int heartsToDraw = Math.min(lives, 10);
            for (int i = 0; i < heartsToDraw; i++) {
                context.drawTextWithShadow(
                        client.textRenderer,
                        "❤",
                        startX + (i * 10),
                        y,
                        0xFF5555
                );
            }
        }
    }
}