package fr.nathanaelle2611.modularvoicechat.server.dispatcher;

import fr.nathanaelle2611.modularvoicechat.api.VoiceDispatchEvent;
import fr.nathanaelle2611.modularvoicechat.api.dispatcher.IVoiceDispatcher;

public class GlobalVoiceDispatcher implements IVoiceDispatcher
{

    @Override
    public void dispatch(VoiceDispatchEvent event)
    {
        event.dispatchToAllExceptSpeaker(100, event.getProperties());
    }

}
