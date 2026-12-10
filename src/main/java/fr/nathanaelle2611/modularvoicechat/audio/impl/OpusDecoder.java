package fr.nathanaelle2611.modularvoicechat.audio.impl;

import fr.nathanaelle2611.modularvoicechat.audio.api.IAudioDecoder;
import net.labymod.opus.OpusCodec;

public class OpusDecoder implements IAudioDecoder
{

    private OpusCodec codec;

    public OpusDecoder(int sampleRate, int channel, int milliseconds)
    {
        this.codec = OpusCodec.newBuilder()
                .withSampleRate(sampleRate)
                .withChannels(channel)
                .withFrameSize(sampleRate / (1000 / milliseconds))
                .build();
    }

    @Override
    public byte[] decoder(byte[] opus)
    {
        return this.codec.decodeFrame(opus);
    }

    @Override
    public void close()
    {
        this.codec.destroy();
    }
}
