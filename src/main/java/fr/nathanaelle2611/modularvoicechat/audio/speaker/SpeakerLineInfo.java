package fr.nathanaelle2611.modularvoicechat.audio.speaker;

import fr.nathanaelle2611.modularvoicechat.util.AudioUtil;

import javax.sound.sampled.SourceDataLine;

/**
 *
 * Modified from U-Team's Voice-Chat (Apache License 2.0, see NOTICE): https://github.com/MC-U-Team/Voice-Chat/blob/1.15.2/audio-client/src/main/java/info/u_team/voice_chat/audio_client/speaker/SpeakerLineInfo.java
 */
public class SpeakerLineInfo
{

    private final SourceDataLine line;

    private long lastAccessed;

    private boolean masterVolumeControlFound;
    private int multiplier;

    public SpeakerLineInfo(SourceDataLine line)
    {
        this.line = line;
        lastAccessed = System.currentTimeMillis();
    }

    public void setMasterVolume(int volume)
    {
        multiplier = AudioUtil.calculateVolumeMultiplier(volume);
    }

    public SourceDataLine getSourceDataLine()
    {
        lastAccessed = System.currentTimeMillis();
        return line;
    }

    public long getLastAccessed()
    {
        return lastAccessed;
    }

    public boolean isMasterVolumeControlFound()
    {
        return masterVolumeControlFound;
    }

    public int getMultiplier()
    {
        return multiplier;
    }

}
