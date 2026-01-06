package sloor.noimmortality.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import sloor.noimmortality.NoOnesImmortal;

public class ClothConfigScreen {

    public static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("No One's Immortal Config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        // ===== GENERAL CATEGORY =====
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

        general.addEntry(entryBuilder.startIntField(Text.literal("Max Lives"), NoOnesImmortal.CONFIG.maxLives)
                .setDefaultValue(3)
                .setMin(1)
                .setMax(100)
                .setTooltip(Text.literal("The number of lives each player starts with"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.maxLives = val)
                .build());

        // ===== HUD CATEGORY =====
        ConfigCategory hud = builder.getOrCreateCategory(Text.literal("HUD Display"));

        hud.addEntry(entryBuilder.startBooleanToggle(Text.literal("Show Lives HUD"), NoOnesImmortal.CONFIG.showLivesHud)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Display your remaining lives on the HUD"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.showLivesHud = val)
                .build());

        hud.addEntry(entryBuilder.startBooleanToggle(Text.literal("Show Hearts in HUD"), NoOnesImmortal.CONFIG.showHeartsInHud)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Display heart symbols next to the lives counter"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.showHeartsInHud = val)
                .build());

        hud.addEntry(entryBuilder.startSelector(Text.literal("Heart Display Style"),
                        new String[]{"MULTIPLE", "SINGLE"},
                        NoOnesImmortal.CONFIG.hudHeartStyle)
                .setDefaultValue("MULTIPLE") // Your preferred default
                .setTooltip(Text.literal("MULTIPLE: row of hearts (up to 10)\nSINGLE: one custom heart + lives count"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.hudHeartStyle = val)
                .build());

        hud.addEntry(entryBuilder.startSelector(Text.literal("HUD Position"),
                        new String[]{"TOP_LEFT", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_RIGHT", "CUSTOM"},
                        NoOnesImmortal.CONFIG.hudPosition)
                .setDefaultValue("TOP_LEFT")
                .setTooltip(Text.literal("Choose where the HUD appears on screen"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.hudPosition = val)
                .build());

        hud.addEntry(entryBuilder.startIntField(Text.literal("Custom HUD X Position"), NoOnesImmortal.CONFIG.hudXPosition)
                .setDefaultValue(10)
                .setMin(0)
                .setMax(1920)
                .setTooltip(Text.literal("X coordinate (only used when position is CUSTOM)"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.hudXPosition = val)
                .build());

        hud.addEntry(entryBuilder.startIntField(Text.literal("Custom HUD Y Position"), NoOnesImmortal.CONFIG.hudYPosition)
                .setDefaultValue(10)
                .setMin(0)
                .setMax(1080)
                .setTooltip(Text.literal("Y coordinate (only used when position is CUSTOM)"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.hudYPosition = val)
                .build());

        hud.addEntry(entryBuilder.startStrField(Text.literal("Custom HUD Text"), NoOnesImmortal.CONFIG.customHudText)
                .setDefaultValue("Lives: %current%/%max%")
                .setTooltip(Text.literal("Customize HUD text. Use %current%, %max%, or %lives%"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.customHudText = val)
                .build());

        // ===== MESSAGES CATEGORY =====
        ConfigCategory messages = builder.getOrCreateCategory(Text.literal("Messages"));

        messages.addEntry(entryBuilder.startBooleanToggle(Text.literal("Enable Death Messages"), NoOnesImmortal.CONFIG.enableDeathMessages)
                .setDefaultValue(true)
                .setTooltip(Text.literal("Show messages when players lose lives"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.enableDeathMessages = val)
                .build());

        //messages.addEntry(entryBuilder.startBooleanToggle(Text.literal("Announce to All Players"), NoOnesImmortal.CONFIG.announceToAll)
        //        .setDefaultValue(false)
        //        .setTooltip(Text.literal("Broadcast death/life loss messages to all players"))
        //        .setSaveConsumer(val -> NoOnesImmortal.CONFIG.announceToAll = val)
        //        .build());

        messages.addEntry(entryBuilder.startStrField(Text.literal("Out of Lives Message"), NoOnesImmortal.CONFIG.outOfLivesMessage)
                .setDefaultValue("§4Your journey ends here. You have run out of lives!")
                .setTooltip(Text.literal("Message shown when a player runs out of lives"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.outOfLivesMessage = val)
                .build());

        messages.addEntry(entryBuilder.startStrField(Text.literal("Lost Life Message"), NoOnesImmortal.CONFIG.lostLifeMessage)
                .setDefaultValue("§cYou lost a life! Remaining: %lives%")
                .setTooltip(Text.literal("Message shown when losing a life (use %lives% for remaining lives)"))
                .setSaveConsumer(val -> NoOnesImmortal.CONFIG.lostLifeMessage = val)
                .build());

        // ===== GAMEPLAY CATEGORY =====
        //ConfigCategory gameplay = builder.getOrCreateCategory(Text.literal("Gameplay"));

        //gameplay.addEntry(entryBuilder.startIntField(Text.literal("Lives Granted Per Kill"), NoOnesImmortal.CONFIG.livesGrantedOnKill)
        //        .setDefaultValue(0)
        //        .setMin(0)
        //        .setMax(10)
        //        .setTooltip(Text.literal("Number of lives gained when killing another player (0 = disabled)"))
        //        .setSaveConsumer(val -> NoOnesImmortal.CONFIG.livesGrantedOnKill = val)
        //        .build());


        builder.setSavingRunnable(() -> {
            NoOnesImmortal.CONFIG.save();
            NoOnesImmortal.LOGGER.info("Config saved from GUI");
        });

        return builder.build();
    }
}