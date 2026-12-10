package fr.nathanaelle2611.modularvoicechat.config;

import fr.nathanaelle2611.modularvoicechat.ModularVoiceChat;
import fr.nathanaelle2611.modularvoicechat.api.dispatcher.IVoiceDispatcher;
import fr.nathanaelle2611.modularvoicechat.server.dispatcher.DistanceBasedVoiceDispatcher;
import fr.nathanaelle2611.modularvoicechat.server.dispatcher.GlobalVoiceDispatcher;
import net.minecraftforge.common.config.Config;

@Config(modid = ModularVoiceChat.MOD_ID, name = ModularVoiceChat.MOD_NAME + "/ServerConfig")
public class ServerConfig
{

    @Config.Comment({"This is the general config of ModularVoiceChat"})
    public static General generalConfig = new General();

    public static class General
    {
        @Config.Comment("The voice-server port, for both TCP and UDP: open both on the firewall.")
        public int port = ModularVoiceChat.DEFAULT_PORT;

        @Config.Comment("Define if the micro on the speaking-players will be rendered.")
        public boolean showWhoSpeak = false;

        @Config.Comment("The used voice-dispatcher")
        public Dispatcher dispatcher = new Dispatcher();

        @Config.Comment({"The address clients connect to for voice. Empty: the address they joined the Minecraft server with.", "Set it if players cannot connect to the voice server, for instance behind a proxy."})
        public String forcedHostname = "";
    }

    public static class Dispatcher
    {
        @Config.Comment({"The DispatchType", " - \"distanced\" for a distance-based voice-dispatch", " - \"global\" for a global, to all players, voice-dispatch"})
        public String dispatchType = "distanced";
        @Config.Comment("With \"distanced\": the distance, in blocks, within which players hear each other.")
        public int maxDistance = 15;
        @Config.Comment("With \"distanced\": lower the volume as the distance grows.")
        public boolean fadeOut = true;

        public IVoiceDispatcher createDispatcher()
        {
            if(this.dispatchType.equalsIgnoreCase("global"))
            {
                return new GlobalVoiceDispatcher();
            }
            else
            {
                return new DistanceBasedVoiceDispatcher(this.maxDistance, this.fadeOut);
            }
        }
    }

}
