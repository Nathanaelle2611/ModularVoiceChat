package fr.nathanaelle2611.modularvoicechat.config;

import com.google.common.collect.Maps;
import com.google.gson.*;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * This class will manage the game-config !
 */
public abstract class GameConfig
{

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /* Just contains the config file as File object */
    private File configFile;

    /* Contains all the config values that has been read from the json config file */
    private final HashMap<String, JsonElement> CONFIG_VALUES = Maps.newHashMap();

    /**
     * Constructor
     */
    public GameConfig(File configFile)
    {
        this.configFile = configFile;
    }

    /**
     * Reading the config file to the Config System
     */
    public void read() throws IOException
    {
        if (this.configFile.exists() && !isConfigValid())
        {
            // Keep the broken file, so a typo does not silently cost the user all their settings.
            File backup = new File(this.configFile.getPath() + ".broken");
            Files.move(this.configFile.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Helpers.LOGGER.warn("{} is not valid JSON: it was renamed {} and the default settings were restored.", this.configFile.getName(), backup.getName());
        }
        if (!this.configFile.exists())
        {
            FileUtils.writeStringToFile(this.configFile, "{}");
        }
        CONFIG_VALUES.clear();
        getConfigAsJsonObject().entrySet().forEach(entry -> CONFIG_VALUES.put(entry.getKey(), entry.getValue()));
    }

    public void save() throws IOException
    {
        JsonObject object = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : CONFIG_VALUES.entrySet())
        {
            object.add(entry.getKey(), entry.getValue());
        }

        FileUtils.writeStringToFile(configFile, GSON.toJson(object));
    }

    /**
     * Returns true if the config file is valid
     */
    private boolean isConfigValid()
    {
        return Helpers.isValidJson(Helpers.readFileToString(this.configFile));
    }

    /**
     * Getting the config file as an JsonObject
     */
    private JsonObject getConfigAsJsonObject()
    {
        return new JsonParser().parse(Helpers.readFileToString(this.configFile)).getAsJsonObject();
    }

    /**
     * Get a JsonElement from the loaded config, with a ConfigProperty, or returns the default ConfigProperty value
     * if the ConfigProperty was not set in the json config file before loading.
     */
    public JsonElement get(ConfigProperty prop)
    {
        return CONFIG_VALUES.getOrDefault(prop.getKey(), prop.getDefaultValue());
    }

    public void set(ConfigProperty prop, JsonElement element)
    {
        CONFIG_VALUES.put(prop.getKey(), element);
        try
        {
            save();
        } catch (IOException e)
        {
            Helpers.LOGGER.error("Could not save " + this.configFile.getName(), e);
        }
    }

    public void initProperty(ConfigProperty prop)
    {
        if(!CONFIG_VALUES.containsKey(prop.getKey()))
        {
            this.set(prop, prop.getDefaultValue());
        }
    }

}
