package fr.nathanaelle2611.modularvoicechat.audio.speaker;

import fr.nathanaelle2611.modularvoicechat.api.VoiceProperties;

import java.util.concurrent.*;

/**
 *
 * Modified from U-Team's Voice-Chat (Apache License 2.0, see NOTICE): https://github.com/MC-U-Team/Voice-Chat/blob/1.15.2/audio-client/src/main/java/info/u_team/voice_chat/audio_client/speaker/SpeakerBuffer.java
 */
public class SpeakerBuffer
{

    private final BlockingQueue<AudioEntry> queue;

    SpeakerBuffer(int size)
    {
        this.queue = new LinkedBlockingQueue<>(size);
    }

    /**
     * @return the next entry, or null if the waiting thread was interrupted (the pusher is closing)
     */
    public AudioEntry getNextPacket()
    {
        try
        {
            return queue.take();
        } catch (InterruptedException ex)
        {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public void pushPacket(byte[] packet, int volumePercent, VoiceProperties properties)
    {
        AudioEntry entry = new AudioEntry(packet, volumePercent, properties);
        if (!queue.offer(entry))
        {
            queue.poll();
            queue.offer(entry);
        }
    }

    public void pushEnd()
    {
        AudioEntry entry= new AudioEntry(true);
        if(!queue.offer(entry))
        {
            queue.poll();
            queue.offer(entry);
        }
    }

    static class AudioEntry
    {
        private byte[] packet;
        private int volumePercent;
        private VoiceProperties properties;

        private boolean end;

        AudioEntry(byte[] packet, int volumePercent, VoiceProperties properties)
        {
            this.packet = packet;
            this.volumePercent = volumePercent;
            this.properties = properties;
        }

        AudioEntry(boolean end)
        {
            this.end = end;
            this.packet = null;
            this.volumePercent = 0;
            this.properties = null;
        }

        public boolean isEnd()
        {
            return end;
        }

        int getVolumePercent()
        {
            return volumePercent;
        }

        byte[] getPacket()
        {
            return packet;
        }

        VoiceProperties getProperties()
        {
            return properties;
        }
    }

}
