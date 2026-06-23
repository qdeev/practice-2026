package ru.alexberd.retrodungeon.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

/**
 * Единая точка управления музыкой, звуками и громкостью.
 *
 * <p>Музыка переключается между экранами, а короткие звуки кэшируются после первой
 * загрузки. Итоговая громкость считается из общей громкости и отдельной громкости
 * музыки или эффектов.</p>
 */
public class AudioManager implements Disposable {
    private static final String MENU_MUSIC_PATH = "sounds/music/menu.ogg";
    private static final String LEVEL_MUSIC_PATH = "sounds/music/level01.ogg";
    private static final String DEATH_SCREEN_MUSIC_PATH = "sounds/music/death_screen.ogg";
    private static final String VICTORY_MUSIC_PATH = "sounds/music/level01_victory.ogg";

    private final GameSettings settings;
    private final ObjectMap<String, Sound> sounds;
    private Music currentMusic;
    private String currentMusicPath;
    private boolean musicPaused;

    public AudioManager(GameSettings settings) {
        this.settings = settings;
        sounds = new ObjectMap<>();
    }

    public void playMenuMusic() {
        playMusic(MENU_MUSIC_PATH);
    }

    public void playLevelMusic() {
        playMusic(LEVEL_MUSIC_PATH);
    }

    public void playDeathScreenMusic() {
        playMusic(DEATH_SCREEN_MUSIC_PATH);
    }

    public void playVictoryMusic() {
        playMusic(VICTORY_MUSIC_PATH);
    }

    public void playSound(String path) {
        playSound(path, 1f);
    }

    public void preloadSound(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        getOrLoadSound(path);
    }

    public void playSound(String path, float baseVolume) {
        if (path == null || path.isEmpty()) {
            return;
        }

        Sound sound = getOrLoadSound(path);
        sound.play(baseVolume * effectiveSfxVolume());
    }

    private Sound getOrLoadSound(String path) {
        Sound sound = sounds.get(path);
        if (sound == null) {
            sound = Gdx.audio.newSound(Gdx.files.internal(path));
            sounds.put(path, sound);
        }
        return sound;
    }

    public void applySettings() {
        if (currentMusic != null) {
            currentMusic.setVolume(effectiveMusicVolume());
        }
    }

    public void pauseMusic() {
        musicPaused = true;
        if (currentMusic != null) {
            currentMusic.pause();
        }
    }

    public void resumeMusic() {
        musicPaused = false;
        if (currentMusic != null && !currentMusic.isPlaying()) {
            currentMusic.setVolume(effectiveMusicVolume());
            currentMusic.play();
        }
    }

    private void playMusic(String path) {
        if (path.equals(currentMusicPath) && currentMusic != null) {
            currentMusic.setVolume(effectiveMusicVolume());
            if (!musicPaused && !currentMusic.isPlaying()) {
                currentMusic.play();
            }
            return;
        }

        disposeCurrentMusic();
        currentMusic = Gdx.audio.newMusic(Gdx.files.internal(path));
        currentMusicPath = path;
        musicPaused = false;
        currentMusic.setLooping(true);
        currentMusic.setVolume(effectiveMusicVolume());
        currentMusic.play();
    }

    private float effectiveMusicVolume() {
        return settings.getMasterVolume() * settings.getMusicVolume();
    }

    private float effectiveSfxVolume() {
        return settings.getMasterVolume() * settings.getSfxVolume();
    }

    private void disposeCurrentMusic() {
        if (currentMusic == null) {
            return;
        }
        currentMusic.stop();
        currentMusic.dispose();
        currentMusic = null;
        currentMusicPath = null;
        musicPaused = false;
    }

    @Override
    public void dispose() {
        disposeCurrentMusic();
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
    }
}
