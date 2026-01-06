package sloor.noimmortality.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import sloor.noimmortality.NoOnesImmortal;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        // Check if Cloth Config is installed
        boolean hasClothConfig = FabricLoader.getInstance().isModLoaded("cloth-config");

        if (hasClothConfig) {
            return parent -> ClothConfigScreen.createConfigScreen(parent);
        } else {
            // Missing dependencies, show a message screen
            return parent -> new SimpleMessageScreen(parent, hasClothConfig);
        }
    }

    private static class SimpleMessageScreen extends Screen {
        private final Screen parent;
        private final boolean hasClothConfig;

        public SimpleMessageScreen(Screen parent, boolean hasClothConfig) {
            super(Text.literal("No One's Immortal Config"));
            this.parent = parent;
            this.hasClothConfig = hasClothConfig;
        }

        @Override
        public void close() {
            if (this.client != null) {
                this.client.setScreen(parent);
            }
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            super.render(context, mouseX, mouseY, delta);

            // Draw background
            this.renderBackground(context, mouseX, mouseY, delta);

            // Draw title
            context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);

            // Build appropriate message based on what's missing
            String message1, message2;
            message1 = "To configure this mod, please install:";
            message2 = "Cloth Config API (from Modrinth or CurseForge)";

            String message3 = "You can find on Modrinth or CurseForge";
            String message4 = "Current settings: Max Lives = " + NoOnesImmortal.CONFIG.maxLives;
            String message5 = "Edit config/no-ones-immortal.json to configure manually";

            context.drawCenteredTextWithShadow(this.textRenderer, message1, this.width / 2, this.height / 2 - 40, 0xFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, message2, this.width / 2, this.height / 2 - 20, 0xFFAAAA);
            context.drawCenteredTextWithShadow(this.textRenderer, message3, this.width / 2, this.height / 2 + 10, 0xAAAAAA);
            context.drawCenteredTextWithShadow(this.textRenderer, message4, this.width / 2, this.height / 2 + 40, 0x55FF55);
            context.drawCenteredTextWithShadow(this.textRenderer, message5, this.width / 2, this.height / 2 + 60, 0xAAAAAA);
        }
    }
}