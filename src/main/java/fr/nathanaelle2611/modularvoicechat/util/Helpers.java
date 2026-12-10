package fr.nathanaelle2611.modularvoicechat.util;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import fr.nathanaelle2611.modularvoicechat.ModularVoiceChat;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.List;

/**
 * This class contain a lot of useful features used in a lot of mod parts
 *
 * @author Nathanaelle2611
 */
public class Helpers
{

    public static final Logger LOGGER = LogManager.getLogger(ModularVoiceChat.MOD_NAME);

    /**
     * Read the content of a file, or return "ERROR" if it cannot be read.
     */
    public static String readFileToString(File file)
    {
        try
        {
            // The platform charset, as the configs have always been written with it.
            return new String(Files.readAllBytes(file.toPath()), Charset.defaultCharset());
        } catch (IOException e)
        {
            LOGGER.error("Could not read " + file.getName(), e);
        }
        return "ERROR";
    }

    public static boolean isValidJson(String json)
    {
        try
        {
            return new JsonParser().parse(json).isJsonObject();
        } catch (JsonParseException e)
        {
            return false;
        }
    }

    public static EntityPlayerMP getPlayerMP(EntityPlayer player)
    {
        if (player instanceof EntityPlayerMP) return (EntityPlayerMP) player;
        return FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUsername(player.getName());
    }

    public static EntityPlayerMP getPlayerByUsername(String name)
    {
        return FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUsername(name);
    }

    public static EntityPlayerMP getPlayerByEntityId(int entityId)
    {
        for (EntityPlayerMP player : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers())
        {
            if (player.getEntityId() == entityId)
            {
                return player;
            }
        }
        return null;
    }

    public static double getPercent(double value, double max)
    {
        return value * 100 / max;
    }

    public static int crossMult(double value, double max, double factor)
    {
        return (int) (value * factor / max);
    }

    public static String[] getStringListAsArray(List<String> list)
    {
        return list.toArray(new String[0]);
    }

    public static void log(String string)
    {
        LOGGER.info(string);
    }

    public static String clientGetPlayerNameForId(int id)
    {
        Entity e = Minecraft.getMinecraft().world.getEntityByID(id);
        if(e == null) return null;
        return e.getName();
    }

}
