package fr.nathanaelle2611.modularvoicechat.api.dispatcher;

import fr.nathanaelle2611.modularvoicechat.api.VoiceDispatchEvent;

/**
 * Represent a Voice-Dispatcher
 */
public interface IVoiceDispatcher
{

    /**
     * Used for dispatching all voices
     * @param event the VoiceDispatchEvent to use
     */
    void dispatch(VoiceDispatchEvent event);

}
