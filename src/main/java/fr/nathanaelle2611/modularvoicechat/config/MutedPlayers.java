package fr.nathanaelle2611.modularvoicechat.config;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Client config manager
 * Using a json because normally, the users won't have to manually edit this.
 */
public class MutedPlayers extends GameConfig
{

    public static final ConfigProperty MUTED_PLAYERS = new ConfigProperty("muted-players", new JsonArray());

    public MutedPlayers(File config)
    {
        super(config);
        try
        {
            read();
        } catch (IOException e)
        {
            Helpers.LOGGER.error("Could not read " + config.getName(), e);
        }
    }

    public boolean isMuted(String playerName)
    {
        for (JsonElement element : this.get(MUTED_PLAYERS).getAsJsonArray())
        {
            if(element.getAsString().equalsIgnoreCase(playerName))
            {
                return true;
            }
        }
        return false;
    }

    public void setMute(String playerName, boolean muted)
    {
        JsonArray array = this.get(MUTED_PLAYERS).getAsJsonArray();
        // Backwards: removing an element shifts the ones after it.
        for (int i = array.size() - 1; i >= 0; i--)
        {
            if(array.get(i).getAsString().equalsIgnoreCase(playerName))
            {
                array.remove(i);
            }
        }
        if(muted)
        {
            array.add(playerName);
        }
        try
        {
            save();
        } catch (IOException e)
        {
            Helpers.LOGGER.error("Could not save the muted players", e);
        }
    }

    @Override
    public void read() throws IOException
    {
        super.read();
        this.initProperty(MUTED_PLAYERS);
    }

    public List<String> getNames()
    {
        List<String> list = Lists.newArrayList();
        for (JsonElement element : this.get(MUTED_PLAYERS).getAsJsonArray())
        {
            list.add(element.getAsString());
        }
        return list;
    }
}
