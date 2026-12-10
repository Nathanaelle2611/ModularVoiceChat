package fr.nathanaelle2611.modularvoicechat.audio.speaker;

import fr.nathanaelle2611.modularvoicechat.api.VoicePlayEvent;
import fr.nathanaelle2611.modularvoicechat.api.VoiceProperties;
import fr.nathanaelle2611.modularvoicechat.audio.api.NoExceptionCloseable;
import fr.nathanaelle2611.modularvoicechat.audio.api.IAudioDecoder;
import fr.nathanaelle2611.modularvoicechat.audio.impl.OpusDecoder;
import net.minecraftforge.common.MinecraftForge;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 *
 * Modified from U-Team's Voice-Chat (Apache License 2.0, see NOTICE): https://github.com/MC-U-Team/Voice-Chat/blob/1.15.2/audio-client/src/main/java/info/u_team/voice_chat/audio_client/speaker/SpeakerBufferPusher.java
 */
public class SpeakerBufferPusher implements NoExceptionCloseable
{

    private final SpeakerBuffer buffer;
    private final IAudioDecoder decoder;
    private final Future<?> future;
    private volatile long lastUsed = System.currentTimeMillis();
    private boolean closed;

    public SpeakerBufferPusher(ExecutorService executor, int id, SpeakerData speakerData)
    {
        this.buffer = new SpeakerBuffer(10);
        this.decoder = new OpusDecoder(48000, 2, 20);
        this.future = executor.submit(() ->
        {
            while (!Thread.currentThread().isInterrupted())
            {
                // Block on the queue before looking at the output line: polling the line first
                // spins on a core whenever no line can be opened.
                SpeakerBuffer.AudioEntry entry = buffer.getNextPacket();
                if (entry == null)
                {
                    return;
                }
                if (entry.isEnd())
                {
                    speakerData.flush(id);
                    continue;
                }
                while (speakerData.isAvailable(id) && speakerData.freeBuffer(id) <= 0)
                {
                    try
                    {
                        Thread.sleep(2);
                    } catch (InterruptedException e)
                    {
                        return;
                    }
                }
                VoicePlayEvent event = new VoicePlayEvent(entry.getPacket(), entry.getVolumePercent(), entry.getProperties());
                MinecraftForge.EVENT_BUS.post(event);
                if (!event.isCanceled())
                {
                    speakerData.write(id, event.getAudioSamples(), event.getVolumePercent());
                }
            }
        });
    }

    public synchronized void decodePush(byte[] opusPacket, int volumePercent, VoiceProperties properties)
    {
        if (!this.closed)
        {
            this.lastUsed = System.currentTimeMillis();
            buffer.pushPacket(decoder.decoder(opusPacket), volumePercent, properties);
        }
    }

    public void end()
    {
        this.lastUsed = System.currentTimeMillis();
        buffer.pushEnd();
    }

    long idleTime(long now)
    {
        return now - this.lastUsed;
    }

    @Override
    public synchronized void close()
    {
        // Same lock as decodePush: the decoder is native and must not be used once destroyed.
        if (!this.closed)
        {
            this.closed = true;
            future.cancel(true);
            decoder.close();
        }
    }

}
