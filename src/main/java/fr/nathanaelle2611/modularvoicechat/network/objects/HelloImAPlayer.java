package fr.nathanaelle2611.modularvoicechat.network.objects;

/**
 * This object will be send from client to the server to inform it that a new player is connected to
 * the voice-server.
 */
public class HelloImAPlayer
{

    /**
     * The player-name.
     */
    public String playerName;

    /**
     * The secret the server gave this player through the Minecraft connection (PacketConnectVoice).
     */
    public String token;

    /**
     * Constructor
     * @param playerName the name of the player that will be assigned to the connection.
     * @param token the secret received from the server for this player.
     */
    public HelloImAPlayer(String playerName, String token)
    {
        this.playerName = playerName;
        this.token = token;
    }

    /**
     * Constructor
     * Empty for serialization
     */
    public HelloImAPlayer()
    {
    }

}
