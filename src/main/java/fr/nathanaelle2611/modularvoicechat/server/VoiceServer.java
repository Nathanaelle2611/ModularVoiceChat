package fr.nathanaelle2611.modularvoicechat.server;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Server;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import fr.nathanaelle2611.modularvoicechat.api.VoiceServerStartEvent;
import fr.nathanaelle2611.modularvoicechat.api.dispatcher.IVoiceDispatcher;
import fr.nathanaelle2611.modularvoicechat.config.ServerConfig;
import fr.nathanaelle2611.modularvoicechat.network.objects.KryoObjects;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VoiceServer
{

    /* Voice connection of each authenticated player, by entity id. Changed from the network thread (handshake,
       dropped sockets) and from the server thread (logout), so every access holds its lock. */
    private final BiMap<Integer, Connection> connections = HashBiMap.create();

    private static final SecureRandom RANDOM = new SecureRandom();

    /* One secret per online player, handed out through the Minecraft connection. The voice port
       is reachable by anyone, so a voice client must prove it holds the secret of the player it claims to be. */
    private final Map<UUID, String> tokens = new ConcurrentHashMap<>();

    private IVoiceDispatcher dispatcher;
    private int port;
    private Server server;

    VoiceServer()
    {
        this.port = ServerConfig.generalConfig.port;
        this.dispatcher = ServerConfig.generalConfig.dispatcher.createDispatcher();
        {
            VoiceServerStartEvent event = new VoiceServerStartEvent(this, this.dispatcher);
            MinecraftForge.EVENT_BUS.post(event);
            if(event.getVoiceDispatcher() != this.dispatcher)
            {
                this.dispatcher = event.getVoiceDispatcher();
            }
        }
        // KryoNet allocates both buffers for every connection, unauthenticated ones included, so they stay small.
        // An Opus frame is at most 1000 bytes.
        this.server = new Server(65536, 8192);
        KryoObjects.registerObjects(this.server.getKryo());
        server.start();
        try
        {
            server.bind(this.port, this.port );
            server.addListener(new KryoNetServerListener(this));
            Helpers.log("Successfully started VoiceServer.");
        } catch (IOException e)
        {
            Helpers.LOGGER.error("Failed to start VoiceServer on port " + this.port, e);
        }
    }

    void register(EntityPlayerMP player, Connection connection)
    {
        synchronized (this.connections)
        {
            // forcePut: a reconnecting client replaces its previous connection.
            this.connections.forcePut(player.getEntityId(), connection);
        }
    }

    void unregister(Connection connection)
    {
        synchronized (this.connections)
        {
            this.connections.inverse().remove(connection);
        }
    }

    private Map<Integer, Connection> snapshot()
    {
        synchronized (this.connections)
        {
            return ImmutableMap.copyOf(this.connections);
        }
    }

    public void sendToAllExcept(EntityPlayerMP except, Object obj)
    {
        for (Map.Entry<Integer, Connection> connectionsEntry : this.snapshot().entrySet())
        {
            if(except == null || connectionsEntry.getKey() != except.getEntityId())
            {
                if(connectionsEntry.getValue() != null)
                {
                    connectionsEntry.getValue().sendUDP(obj);
                }
            }
        }
    }

    public void send(EntityPlayerMP dest, Object obj)
    {
        Connection connection = getPlayerConnection(dest);
        if(connection != null)
        {
            connection.sendUDP(obj);
        }
    }

    public boolean isPlayerConnected(EntityPlayer player)
    {
        return getPlayerConnection(player)!= null;
    }

    public Connection getPlayerConnection(EntityPlayer player)
    {
        if (player == null)
        {
            return null;
        }
        synchronized (this.connections)
        {
            return this.connections.get(player.getEntityId());
        }
    }

    public boolean hasAssignedPlayer(Connection connection)
    {
        return getPlayer(connection) != null;
    }

    public EntityPlayerMP getPlayer(Connection connection)
    {
        Integer entityId;
        synchronized (this.connections)
        {
            entityId = this.connections.inverse().get(connection);
        }
        return entityId == null ? null : Helpers.getPlayerByEntityId(entityId);
    }

    public String issueToken(EntityPlayerMP player)
    {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String token = Base64.getEncoder().encodeToString(bytes);
        this.tokens.put(player.getUniqueID(), token);
        return token;
    }

    public boolean checkToken(EntityPlayerMP player, String token)
    {
        String expected = this.tokens.get(player.getUniqueID());
        // Constant-time comparison, so the answer time does not leak how much of the token was right.
        return expected != null && token != null
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Revoke the player's token and close their voice connection, once they leave the Minecraft server.
     */
    public void forget(EntityPlayerMP player)
    {
        this.tokens.remove(player.getUniqueID());
        Connection connection = getPlayerConnection(player);
        if (connection != null)
        {
            // KryoNet runs the disconnect listener on this thread, which unregisters the connection.
            connection.close();
        }
    }

    public void close()
    {
        // stop(), not close(): close() keeps KryoNet's update thread running.
        this.server.stop();
        Helpers.log("Successfully closed VoiceServer.");
    }

    public int getPort()
    {
        return port;
    }

    public List<EntityPlayerMP> getConnectedPlayers()
    {
        List<EntityPlayerMP> list = Lists.newArrayList();
        for (Map.Entry<Integer, Connection> entry : this.snapshot().entrySet())
        {
            EntityPlayerMP player = Helpers.getPlayerByEntityId(entry.getKey());
            Connection conn = entry.getValue();
            if(player != null && conn != null && conn.isConnected())
            {
                list.add(player);
            }
        }
        return list;
    }

    public IVoiceDispatcher getVoiceDispatcher()
    {
        return dispatcher;
    }
}
