package ru.alexberd.retrodungeon;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import ru.alexberd.retrodungeon.game.AudioManager;
import ru.alexberd.retrodungeon.game.GameSettings;
import ru.alexberd.retrodungeon.screen.GameScreen;
import ru.alexberd.retrodungeon.screen.DeathScreen;
import ru.alexberd.retrodungeon.screen.LevelSelectScreen;
import ru.alexberd.retrodungeon.screen.MainMenuScreen;
import ru.alexberd.retrodungeon.screen.OptionsScreen;
import ru.alexberd.retrodungeon.screen.VictoryScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MyGdxGame extends Game {
    private GameSettings settings;
    private AudioManager audioManager;
    private GameScreen suspendedGameScreen;

    @Override
    public void create() {
        settings = new GameSettings();
        audioManager = new AudioManager(settings);
        setScreen(new MainMenuScreen(this));
    }

    public void startNewGame() {
        changeScreen(new GameScreen(this, audioManager));
    }

    public void showLevelSelect() {
        changeScreen(new LevelSelectScreen(this));
    }

    public void showOptions() {
        changeScreen(new OptionsScreen(this, settings));
    }

    public void showOptionsFromGame(GameScreen gameScreen) {
        if (getScreen() != gameScreen) {
            return;
        }
        suspendedGameScreen = gameScreen;
        setScreen(new OptionsScreen(this, settings, true));
    }

    public void returnToPausedGame() {
        if (suspendedGameScreen == null) {
            showMainMenu();
            return;
        }

        Screen optionsScreen = getScreen();
        GameScreen gameScreen = suspendedGameScreen;
        suspendedGameScreen = null;
        setScreen(gameScreen);
        if (optionsScreen != null) {
            optionsScreen.dispose();
        }
    }

    public void showMainMenu() {
        disposeSuspendedGame();
        changeScreen(new MainMenuScreen(this));
    }

    public void showDeathScreen() {
        changeScreen(new DeathScreen(this));
    }

    public void showVictoryScreen() {
        changeScreen(new VictoryScreen(this));
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }

    private void changeScreen(Screen nextScreen) {
        Screen previousScreen = getScreen();
        setScreen(nextScreen);
        if (previousScreen != null) {
            previousScreen.dispose();
        }
    }

    private void disposeSuspendedGame() {
        if (suspendedGameScreen != null && suspendedGameScreen != getScreen()) {
            suspendedGameScreen.dispose();
        }
        suspendedGameScreen = null;
    }

    @Override
    public void dispose() {
        settings.save();
        if (getScreen() != null) {
            getScreen().dispose();
        }
        disposeSuspendedGame();
        if (audioManager != null) {
            audioManager.dispose();
        }
        super.dispose();
    }
}
