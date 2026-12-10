package fr.nathanaelle2611.modularvoicechat.audio.speaker;

import fr.nathanaelle2611.modularvoicechat.api.VoiceProperties;
import fr.nathanaelle2611.modularvoicechat.audio.api.NoExceptionCloseable;
import fr.nathanaelle2611.modularvoicechat.util.ThreadUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * Modified from U-Team's Voice-Chat (Apache License 2.0, see NOTICE): https://github.com/MC-U-Team/Voice-Chat/blob/1.15.2/audio-client/src/main/java/info/u_team/voice_chat/audio_client/speaker/SpeakerPlayer.java
 */
public class SpeakerPlayer implements NoExceptionCloseable
{

    /* A speaker unheard for this long gives back its thread and its decoder. */
    private static final long IDLE_MILLIS = 60_000;

    private final ExecutorService executor = Executors.newCachedThreadPool(ThreadUtil.createDaemonFactory("speaker player"));

    private final SpeakerData speakerData;

    // Filled from the network thread, cleared from the game thread.
    private final Map<Integer, SpeakerBufferPusher> bufferMap = new ConcurrentHashMap<>();

    public SpeakerPlayer(SpeakerData speakerData)
    {
        this.speakerData = speakerData;
    }

    public void accept(int id, byte[] opusPacket, int volumePercent, VoiceProperties properties)
    {
        if (speakerData.isAvailable(id))
        {
            SpeakerBufferPusher pusher = bufferMap.get(id);
            if (pusher == null)
            {
                this.closeIdle();
                pusher = bufferMap.computeIfAbsent(id, key -> new SpeakerBufferPusher(executor, key, speakerData));
            }
            if (opusPacket == null)
            {
                pusher.end();
            }
            else
            {
                pusher.decodePush(opusPacket, volumePercent, properties);
            }
        }
    }

    private void closeIdle()
    {
        long now = System.currentTimeMillis();
        bufferMap.values().removeIf(pusher ->
        {
            boolean idle = pusher.idleTime(now) > IDLE_MILLIS;
            if (idle)
            {
                pusher.close();
            }
            return idle;
        });
    }

    @Override
    public void close()
    {
        bufferMap.values().forEach(SpeakerBufferPusher::close);
        bufferMap.clear();
        executor.shutdown();
    }
}
