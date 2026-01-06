package sloor.noimmortality.config;


import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import sloor.noimmortality.NoOnesImmortal;

/**
 * This class is only loaded when Cloth Config is installed.
 * Keep it in a separate file so it doesn't cause ClassNotFoundException.
 */
public class ClothConfigScreen {

    public static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("No One's Immortal Config"));

        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        general.addEntry(entryBuilder.startIntField(Text.literal("Max Lives"), NoOnesImmortal.CONFIG.maxLives)
                .setDefaultValue(3)
                .setMin(1)
                .setMax(100)
                .setTooltip(Text.literal("The number of lives each player starts with"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.maxLives = val)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(Text.literal("Enable Death Messages"), NoOnesImmortal.CONFIG.enableDeathMessages)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Show messages when players lose lives"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.enableDeathMessages = val)
                .build());

        general.addEntry(entryBuilder.startStrField(Text.literal("Out of Lives Message"), NoOnesImmortal.CONFIG.outOfLivesMessage)
                .setDefaultValue("§4Your journey ends here. You have run out of lives!")
                .setTooltip(Text.literal("Message shown when a player runs out of lives"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.outOfLivesMessage = val)
                .build());

        general.addEntry(entryBuilder.startStrField(Text.literal("Lost Life Message"), NoOnesImmortal.CONFIG.lostLifeMessage)
                .setDefaultValue("§cYou lost a life! Remaining: %lives%")
                .setTooltip(Text.literal("Message shown when losing a life (use %lives% for remaining lives)"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.lostLifeMessage = val)
                .build());

        builder.setSavingRunnable(() -> {
            NoOnesImmortal.CONFIG.save();
            NoOnesImmortal.LOGGER.info("Config saved from GUI");
        });

        return builder.build();
    }
}