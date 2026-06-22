package ru.alexberd.retrodungeon.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.math.MathUtils;

public class GameSettings {
    private static final String PREFERENCES_NAME = "retrodungeon-settings";
    private static final String MASTER_VOLUME_KEY = "masterVolume";
    private static final String MUSIC_VOLUME_KEY = "musicVolume";
    private static final String SFX_VOLUME_KEY = "sfxVolume";

    private final Preferences preferences;
    private float masterVolume;
    private float musicVolume;
    private float sfxVolume;

    public GameSettings() {
        preferences = Gdx.app.getPreferences(PREFERENCES_NAME);
        masterVolume = preferences.getFloat(MASTER_VOLUME_KEY, 1f);
        musicVolume = preferences.getFloat(MUSIC_VOLUME_KEY, 1f);
        sfxVolume = preferences.getFloat(SFX_VOLUME_KEY, 1f);
    }

    public float getMasterVolume() {
        return masterVolume;
    }

    public void setMasterVolume(float masterVolume) {
        this.masterVolume = MathUtils.clamp(masterVolume, 0f, 1f);
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(float musicVolume) {
        this.musicVolume = MathUtils.clamp(musicVolume, 0f, 1f);
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = MathUtils.clamp(sfxVolume, 0f, 1f);
    }

    public void save() {
        preferences.putFloat(MASTER_VOLUME_KEY, masterVolume);
        preferences.putFloat(MUSIC_VOLUME_KEY, musicVolume);
        preferences.putFloat(SFX_VOLUME_KEY, sfxVolume);
        preferences.flush();
    }
}
