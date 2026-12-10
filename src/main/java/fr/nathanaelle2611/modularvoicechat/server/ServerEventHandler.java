package fr.nathanaelle2611.modularvoicechat.server;

import fr.nathanaelle2611.modularvoicechat.config.ServerConfig;
import fr.nathanaelle2611.modularvoicechat.network.vanilla.PacketConnectVoice;
import fr.nathanaelle2611.modularvoicechat.network.vanilla.VanillaPacketHandler;
import fr.nathanaelle2611.modularvoicechat.util.Helpers;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class ServerEventHandler
{

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        if (VoiceServerManager.isStarted())
        {
            EntityPlayerMP player = Helpers.getPlayerMP(event.player);
            VoiceServer server = VoiceServerManager.getServer();
            Helpers.log("Requesting " + player.getName() + " to connect to voice-server... Sending packet.");
            VanillaPacketHandler.getInstance().getNetwork().sendTo(new PacketConnectVoice(ServerConfig.generalConfig.forcedHostname, server.getPort(), player.getName(), server.issueToken(player), ServerConfig.generalConfig.showWhoSpeak), player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        if (VoiceServerManager.isStarted())
        {
            VoiceServerManager.getServer().forget(Helpers.getPlayerMP(event.player));
        }
    }

}
