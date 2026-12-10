package fr.nathanaelle2611.modularvoicechat.client.voice;

import com.esotericsoftware.kryonet.Client;
import fr.nathanaelle2611.modularvoicechat.ModularVoiceChat;
import fr.nathanaelle2611.modularvoicechat.network.objects.HelloImAPlayer;
import fr.nathanaelle2611.modularvoicechat.network.objects.KryoObjects;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextComponentString;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * The VoiceClient
 */
public class VoiceClient
{
    /* The server port */
    private int port;
    /* The server host */
    private String host;
    /* The Client */
    private Client client;
    /* Secret the VoiceServer expects for this player */
    private final String token;
    /* Is handshake done. Set by the network thread, read by the reconnect thread. */
    private volatile boolean handshakeDone = false;

    private final ScheduledExecutorService RECONNECT_SERVICE = Executors.newSingleThreadScheduledExecutor();

    /**
     * Constructor
     * @param playerName the player name
     * @param port the server port
     * @param token the secret received from the Minecraft server
     */
    VoiceClient(String playerName, String host, int port, String token)
    {
        this.port = port;
        this.host = host;
        this.token = token;
        // Write buffer, object buffer: an Opus frame is at most 1000 bytes.
        this.client = new Client(65536, 8192);
        client.start();
        KryoObjects.registerObjects(client.getKryo());
        client.addListener(new KryoNetClientListener(this));
        RECONNECT_SERVICE.scheduleAtFixedRate(() -> {
            if(!this.client.isConnected() && host != null)
            {
                try
                {
                    Helpers.log("Connecting to the VoiceServer " + host + ":" + this.port);
                    client.connect(5000, host, port, port);
                    this.authenticate(playerName);
                } catch (IOException e)
                {
                    Helpers.LOGGER.error("Failed to connect to VoiceServer.", e);
                    tellPlayer("§4[" + ModularVoiceChat.MOD_NAME + "] §c" + I18n.format("mvc.error.cantconnect"));
                }
            }
            else if(host == null)
            {
                Helpers.log("Host is null!");
            }
            else if(!isHandshakeDone())
            {
                {
                    this.authenticate(playerName);
                }
            }
        }, 5, 15, TimeUnit.SECONDS);


    }

    public void setHandshakeDone()
    {
        this.handshakeDone = true;
        Helpers.log("Authenticated with the VoiceServer.");
        tellPlayer("§2[" + ModularVoiceChat.MOD_NAME + "] §a" + I18n.format("mvc.messages.connected"));
    }

    /**
     * Chat messages go through the game thread: the network threads may get here after the player left.
     */
    private static void tellPlayer(String message)
    {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() ->
        {
            if (mc.player != null)
            {
                mc.player.sendMessage(new TextComponentString(message));
            }
        });
    }

    public boolean isHandshakeDone()
    {
        return handshakeDone;
    }

    /**
     * Send a packet to server
     * @param object packet
     */
    public void send(Object object)
    {
        this.client.sendUDP(object);
    }

    /**
     * Authenticate with a given name
     * @param name player name
     */
    private void authenticate(String name)
    {
        Helpers.log("Try authenticate with username " + name);
        send(new HelloImAPlayer(name, this.token));
    }

    /**
     * Close the VoiceClient
     */
    public void close()
    {
        this.RECONNECT_SERVICE.shutdown();
        // stop(), not close(): close() keeps KryoNet's update thread running.
        this.client.stop();
    }

    /**
     * Check if the connection is connected to server
     * @return true if client is connected
     */
    public boolean isConnected()
    {
        return this.client != null && this.client.isConnected();
    }

}
