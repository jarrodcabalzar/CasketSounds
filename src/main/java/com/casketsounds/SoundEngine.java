package com.casketsounds;

import lombok.extern.slf4j.Slf4j;
import net.runelite.client.audio.AudioPlayer;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.io.BufferedInputStream;
import java.io.InputStream;

@Singleton
@Slf4j
public class SoundEngine {

    @Inject
    private CasketSoundsConfig config;

    @Inject
    private AudioPlayer audioPlayer;

    public void playClip(Sound sound) {
        float gain = 20f * (float) Math.log10(config.announcementVolume() / 100f);

        try (InputStream stream = new BufferedInputStream(FileManager.getSoundStream(sound))) {
            audioPlayer.play(stream, gain);
        } catch (Exception e) {
            log.warn("Failed to play Casket Sounds sound: " + sound, e);
        }
    }
}
