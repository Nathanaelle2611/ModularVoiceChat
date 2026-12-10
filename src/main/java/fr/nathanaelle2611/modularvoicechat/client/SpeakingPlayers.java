package fr.nathanaelle2611.modularvoicechat.client;

import net.minecraft.entity.player.EntityPlayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SpeakingPlayers
{

    // Written by the audio threads, read by the render thread.
    private static final Map<Integer, Long> SPEAKING_PLAYERS = new ConcurrentHashMap<>();

    public static boolean isTalking(EntityPlayer player)
    {
        return System.currentTimeMillis() - getTalkingValue(player) < 200;
    }

    public static void updateTalking(int id)
    {
        SPEAKING_PLAYERS.put(id, System.currentTimeMillis());
    }

    private static long getTalkingValue(EntityPlayer player)
    {
        return SPEAKING_PLAYERS.getOrDefault(player.getEntityId(), 0L);
    }


}
