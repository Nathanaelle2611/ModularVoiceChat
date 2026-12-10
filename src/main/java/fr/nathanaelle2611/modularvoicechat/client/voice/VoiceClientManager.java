package fr.nathanaelle2611.modularvoicechat.client.voice;

/**
 * Static VoiceClient manager
 * Used for simply access to the VoiceClient
 */
public class VoiceClientManager
{

    /* The client instance */
    // Set from the network thread, read every frame by the render thread.
    private static volatile VoiceClient INSTANCE;

    /**
     * Start the VoiceClient
     * @param playerName the player name
     * @param host VoiceServer hostname
     * @param port VoiceServer port
     * @param token secret to present to the VoiceServer
     */
    public static synchronized void start(String playerName, String host, int port, String token)
    {
        if(isStarted())
        {
            stop();
        }
        INSTANCE = new VoiceClient(playerName, host, port, token);
    }

    /**
     * Stop the VoiceClient
     */
    public static synchronized void stop()
    {
        if (INSTANCE != null)
        {
            INSTANCE.close();
            INSTANCE = null;
        }
    }

    /**
     * Check if VoiceClient is started
     * @return true if VoiceClient is running
     */
    public static boolean isStarted()
    {
        return INSTANCE != null;
    }

    /**
     * Simply the VoiceClient getter
     * @return VoiceClient instance
     */
    public static VoiceClient getClient()
    {
        return INSTANCE;
    }

}