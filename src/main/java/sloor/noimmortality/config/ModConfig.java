package sloor.noimmortality.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import sloor.noimmortality.NoOnesImmortal;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    // Default values
    public int maxLives = 3;
    public boolean enableDeathMessages = true;
    public String outOfLivesMessage = "§4Your journey ends here. You have run out of lives!";
    public String lostLifeMessage = "§cYou lost a life! Remaining: %lives%";

    // Hud Configuration
    public boolean showLivesHud = true;
    public boolean showHeartsInHud = true;
    public String hudHeartStyle = "MULTIPLE"; // Options: "MULTIPLE", "SINGLE"
    public int hudXPosition = 10;
    public int hudYPosition = 10;
    public String hudPosition = "TOP_LEFT"; // TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    public String customHudText = "Lives: %current%/%max%";

    // Gson for JSON serialization
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "config/no-ones-immortal.json";

    /**
     * Load config from file, or create default if it doesn't exist
     */
    public static ModConfig load() {
        File configFile = new File(CONFIG_FILE);
        
        // Create config directory if it doesn't exist
        configFile.getParentFile().mkdirs();

        // If config doesn't exist, create it with defaults
        if (!configFile.exists()) {
            ModConfig defaultConfig = new ModConfig();
            defaultConfig.save();
            NoOnesImmortal.LOGGER.info("Created default config file at {}", CONFIG_FILE);
            return defaultConfig;
        }

        // Load existing config
        try (FileReader reader = new FileReader(configFile)) {
            ModConfig config = GSON.fromJson(reader, ModConfig.class);
            NoOnesImmortal.LOGGER.info("Loaded config from {}", CONFIG_FILE);
            return config;
        } catch (IOException e) {
            NoOnesImmortal.LOGGER.error("Failed to load config, using defaults", e);
            return new ModConfig();
        }
    }

    /**
     * Save config to file
     */
    public void save() {
        File configFile = new File(CONFIG_FILE);
        configFile.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(configFile)) {
            GSON.toJson(this, writer);
            NoOnesImmortal.LOGGER.info("Saved config to {}", CONFIG_FILE);
        } catch (IOException e) {
            NoOnesImmortal.LOGGER.error("Failed to save config", e);
        }
    }
}
