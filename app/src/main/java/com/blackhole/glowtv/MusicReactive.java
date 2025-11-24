package com.blackhole.glowtv;

/**
 * Interface for music reactive objects (stub for TV version - no music features)
 */
public interface MusicReactive {
    void onMusicData(float bassLevel, float midLevel, float trebleLevel,
                     float volumeLevel, float beatIntensity, boolean isBeat);
    void setMusicReactive(boolean enabled);
    boolean isMusicReactive();
}
