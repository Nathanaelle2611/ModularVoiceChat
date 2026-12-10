package fr.nathanaelle2611.modularvoicechat.server;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import fr.nathanaelle2611.modularvoicechat.api.VoiceDispatchEvent;
import fr.nathanaelle2611.modularvoicechat.api.VoiceProperties;
import fr.nathanaelle2611.modularvoicechat.network.objects.*;
import fr.nathanaelle2611.modularvoicechat.proxy.CommonProxy;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class KryoNetServerListener extends Listener
{

    private final VoiceServer voiceServer;

    KryoNetServerListener(VoiceServer server)
    {
        this.voiceServer = server;
    }

    @Override
    public void disconnected(Connection connection)
    {
        super.disconnected(connection);
        this.voiceServer.unregister(connection);
    }

    @Override
    public void received(Connection connection, Object object)
    {
        // KryoNet's thread only survives IOExceptions: anything else thrown here, an addon's event handler included,
        // would stop the voice server for every player.
        try
        {
            this.handle(connection, object);
        } catch (RuntimeException e)
        {
            Helpers.LOGGER.error("Error while handling a voice packet", e);
        }
        super.received(connection, object);
    }

    private void handle(Connection connection, Object object)
    {
        if (object instanceof HelloImAPlayer)
        {
            HelloImAPlayer hello = (HelloImAPlayer) object;
            // The player list belongs to the server thread.
            FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> this.authenticate(connection, hello));
            return;
        }

        // Voice packets stay on this thread, so latency does not depend on the server's tick rate.
        EntityPlayerMP player = this.voiceServer.getPlayer(connection);
        if (player == null)
        {
            return;
        }
        if (object instanceof VoiceToServer)
        {
            if (!CommonProxy.getMutedPlayers().isMuted(player.getName()))
            {
                VoiceToServer voiceToServer = (VoiceToServer) object;
                VoiceDispatchEvent event = new VoiceDispatchEvent(voiceServer, player, voiceToServer.opusBytes, VoiceProperties.empty());
                MinecraftForge.EVENT_BUS.post(event);
                if (!event.isCanceled())
                {
                    event.getVoiceServer().getVoiceDispatcher().dispatch(event);
                }
                event.finalizeDispatch();
            }
            else
            {
                player.connection.sendPacket(new SPacketTitle(SPacketTitle.Type.ACTIONBAR, new TextComponentTranslation("mvc.error.muted"), 1, 1, 1));
            }
        }
        else if (object instanceof VoiceEndToServer)
        {
            this.voiceServer.sendToAllExcept(player, new VoiceEndToClient(player.getEntityId()));
        }
    }

    private void authenticate(Connection connection, HelloImAPlayer hello)
    {
        // hello.playerName comes from an unauthenticated socket: it is never written to the logs.
        EntityPlayerMP playerMP = hello.playerName == null ? null : Helpers.getPlayerByUsername(hello.playerName);
        if (playerMP != null && this.voiceServer.checkToken(playerMP, hello.token))
        {
            this.voiceServer.register(playerMP, connection);
            Helpers.log("Successfully added " + playerMP.getName() + " to voice-server connected-players!");
            connection.sendTCP(new HelloYouAreAPlayer());
        }
        else
        {
            Helpers.log("Rejected a voice connection from " + connection.getRemoteAddressTCP() + ": unknown player or wrong token.");
            connection.close();
        }
    }
}
