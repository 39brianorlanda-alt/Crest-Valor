package com.knightgame.audio;

import com.knightgame.core.GameConfig;
import java.io.File;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.*;

public class SoundManager {
    private final Map<String, Clip[]> sfxPools = new HashMap<>();
    private final Map<String, Integer> poolCursor = new HashMap<>();
    private boolean muted = false;
    private float volume = 0.8f;

    private Object jfxMediaPlayer;
    private Clip bgmClip;
    private volatile boolean synthPlaying = false;
    private Thread synthThread;

    public SoundManager() {
        String dir = GameConfig.ASSETS_DIR;
        loadSfxPool("jump", dir + "jump.wav", 3);
        loadSfxPool("coin", dir + "coin.wav", 4);
        loadSfxPool("power_up", dir + "power_up.wav", 3);
        loadSfxPool("hurt", dir + "hurt.wav", 2);
        loadSfxPool("explosion", dir + "explosion.wav", 3);
        loadSfxPool("tap", dir + "tap.wav", 4);

        initBackgroundMusic(dir + "time_for_adventure.mp3", dir + "time_for_adventure.wav");
    }

    private void loadSfxPool(String key, String path, int voices) {
        File file = new File(path);
        if (!file.exists())
            return;
        Clip[] pool = new Clip[voices];
        int loadedCount = 0;
        for (int i = 0; i < voices; i++) {
            try (AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                pool[i] = clip;
                loadedCount++;
            } catch (Exception ignored) {
            }
        }
        if (loadedCount > 0) {
            sfxPools.put(key, pool);
            poolCursor.put(key, 0);
        }
    }

    public void playSfx(String key) {
        if (muted)
            return;
        Clip[] pool = sfxPools.get(key);
        if (pool == null || pool.length == 0)
            return;

        int idx = poolCursor.getOrDefault(key, 0);
        Clip clip = pool[idx];
        poolCursor.put(key, (idx + 1) % pool.length);

        if (clip != null) {
            try {
                if (clip.isRunning())
                    clip.stop();
                clip.setFramePosition(0);
                applyClipGain(clip, volume);
                clip.start();
            } catch (Exception ignored) {
            }
        }
    }

    private void initBackgroundMusic(String mp3Path, String fallbackWavPath) {
        File mp3File = new File(mp3Path);

        if (mp3File.exists()) {
            // 1. Try JavaFX MediaPlayer
            try {
                Class<?> platformClass = Class.forName("javafx.application.Platform");
                try {
                    Method startup = platformClass.getMethod("startup", Runnable.class);
                    startup.invoke(null, (Runnable) () -> {
                    });
                } catch (Exception ignored) {
                }

                Class<?> mediaClass = Class.forName("javafx.scene.media.Media");
                Class<?> playerClass = Class.forName("javafx.scene.media.MediaPlayer");
                Object media = mediaClass.getConstructor(String.class).newInstance(mp3File.toURI().toString());
                jfxMediaPlayer = playerClass.getConstructor(mediaClass).newInstance(media);

                Method setCycleCount = playerClass.getMethod("setCycleCount", int.class);
                setCycleCount.invoke(jfxMediaPlayer, -1);
                Method setVolume = playerClass.getMethod("setVolume", double.class);
                setVolume.invoke(jfxMediaPlayer, volume * 0.65);
                return;
            } catch (Throwable ignored) {
            }

            // 2. Try AudioSystem MP3 SPI (JLayer / MP3SPI)
            try (AudioInputStream raw = AudioSystem.getAudioInputStream(mp3File)) {
                AudioFormat base = raw.getFormat();
                float rate = (base.getSampleRate() == AudioSystem.NOT_SPECIFIED || base.getSampleRate() <= 0)
                        ? 44100f
                        : base.getSampleRate();
                int channels = (base.getChannels() <= 0) ? 2 : base.getChannels();
                AudioFormat decoded = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        rate, 16, channels, channels * 2, rate, false);
                try (AudioInputStream dais = AudioSystem.getAudioInputStream(decoded, raw)) {
                    bgmClip = AudioSystem.getClip();
                    bgmClip.open(dais);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }

        // 3. Fallback WAV if present
        File wavFile = new File(fallbackWavPath);
        if (wavFile.exists()) {
            try (AudioInputStream ais = AudioSystem.getAudioInputStream(wavFile)) {
                bgmClip = AudioSystem.getClip();
                bgmClip.open(ais);
                return;
            } catch (Exception ignored) {
            }
        }

        // 4. Built-in chiptune adventure loop fallback when MP3 decoder isn't on
        // classpath
        setupSynthFallback();
    }

    private void setupSynthFallback() {
        synthThread = new Thread(() -> {
            // Cheerful ascending adventure motif (C5, E5, G5, A5, G5, E5, D5, G4)
            double[] freqs = { 523.25, 659.25, 783.99, 880.00, 783.99, 659.25, 587.33, 392.00 };
            float sampleRate = 22050f;
            AudioFormat fmt = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
                line.open(fmt, 4096);
                line.start();
                int noteSamples = (int) (sampleRate * 0.22);
                byte[] buf = new byte[noteSamples];
                int step = 0;

                while (true) {
                    if (!synthPlaying || muted) {
                        line.stop();
                        Thread.sleep(60);
                        if (synthPlaying && !muted)
                            line.start();
                        continue;
                    }
                    double freq = freqs[step % freqs.length];
                    for (int i = 0; i < noteSamples; i++) {
                        double t = i / (double) noteSamples;
                        double env = Math.sin(Math.min(1.0, t * 8.0) * Math.PI * 0.5) * (1.0 - t * 0.35);
                        double wave = Math.sin(2.0 * Math.PI * freq * (i / sampleRate));
                        buf[i] = (byte) (wave * env * 26.0 * volume);
                    }
                    line.write(buf, 0, buf.length);
                    step++;
                }
            } catch (Exception ignored) {
            }
        }, "AdventureSynthBGM");
        synthThread.setDaemon(true);
        synthThread.start();
    }

    public void startMusic() {
        if (muted)
            return;
        try {
            if (jfxMediaPlayer != null) {
                jfxMediaPlayer.getClass().getMethod("play").invoke(jfxMediaPlayer);
            } else if (bgmClip != null) {
                if (!bgmClip.isRunning()) {
                    applyClipGain(bgmClip, volume * 0.65f);
                    bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                }
            } else {
                synthPlaying = true;
            }
        } catch (Exception ignored) {
        }
    }

    public void stopMusic() {
        synthPlaying = false;
        try {
            if (jfxMediaPlayer != null) {
                jfxMediaPlayer.getClass().getMethod("pause").invoke(jfxMediaPlayer);
            } else if (bgmClip != null) {
                bgmClip.stop();
            }
        } catch (Exception ignored) {
        }
    }

    public void toggleMute() {
        muted = !muted;
        if (muted) {
            stopMusic();
        } else {
            startMusic();
        }
    }

    public boolean isMuted() {
        return muted;
    }

    private void applyClipGain(Clip clip, float linearVolume) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (20.0 * Math.log10(Math.max(0.0001, linearVolume)));
                dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
                gain.setValue(dB);
            }
        } catch (Exception ignored) {
        }
    }
}