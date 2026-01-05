package sloor.noimmortality.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;
import sloor.noimmortality.NoOnesImmortal;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {

        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.literal("No One's Immortal Config"));

            ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            general.addEntry(entryBuilder.startIntField(Text.literal("Max Lives"), NoOnesImmortal.CONFIG.maxLives)
                    .setDefaultValue(3)
                    .setMin(1)
                    .setMax(100)
                    .setSaveConsumer(val -> NoOnesImmortal.CONFIG.maxLives = val)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(Text.literal("Death Messages"), NoOnesImmortal.CONFIG.enableDeathMessages)
                    .setDefaultValue(true)
                    .setSaveConsumer(val -> NoOnesImmortal.CONFIG.enableDeathMessages = val)
                    .build());

            builder.setSavingRunnable(() -> NoOnesImmortal.CONFIG.save());

            return builder.build();
        };
    }
}
