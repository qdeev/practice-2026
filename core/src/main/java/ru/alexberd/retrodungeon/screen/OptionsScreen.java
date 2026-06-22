package ru.alexberd.retrodungeon.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import ru.alexberd.retrodungeon.MyGdxGame;
import ru.alexberd.retrodungeon.game.GameSettings;
import ru.alexberd.retrodungeon.ui.MenuBackgroundRenderer;
import ru.alexberd.retrodungeon.ui.MenuUiResources;

public class OptionsScreen extends ScreenAdapter {
    private static final String BACKGROUND_PATH = "textures/ui/options_background.png";
    private static final float VIRTUAL_WIDTH = 960f;
    private static final float VIRTUAL_HEIGHT = 540f;

    private final MyGdxGame game;
    private final GameSettings settings;
    private final boolean returnToPausedGame;
    private final Stage stage;
    private final MenuBackgroundRenderer backgroundRenderer;
    private final MenuUiResources uiResources;

    public OptionsScreen(MyGdxGame game, GameSettings settings) {
        this(game, settings, false);
    }

    public OptionsScreen(MyGdxGame game, GameSettings settings, boolean returnToPausedGame) {
        this.game = game;
        this.settings = settings;
        this.returnToPausedGame = returnToPausedGame;
        stage = new Stage(new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));
        backgroundRenderer = new MenuBackgroundRenderer(BACKGROUND_PATH);
        uiResources = new MenuUiResources();
        buildUi();
    }

    private void buildUi() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();
        stage.addActor(root);

        Label title = new Label("OPTIONS", uiResources.getLabelStyle());
        title.setFontScale(uiResources.getTitleFontScale());
        root.add(title).colspan(3).padBottom(42f).row();

        addVolumeRow(root, "Master Volume", settings.getMasterVolume(), value -> {
            settings.setMasterVolume(value);
            game.getAudioManager().applySettings();
        });
        addVolumeRow(root, "Music Volume", settings.getMusicVolume(), value -> {
            settings.setMusicVolume(value);
            game.getAudioManager().applySettings();
        });
        addVolumeRow(root, "SFX Volume", settings.getSfxVolume(), settings::setSfxVolume);

        TextButton back = new TextButton("Back", uiResources.getButtonStyle());
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                returnToMenu();
            }
        });
        root.add(back).colspan(3).width(260f).height(58f).padTop(42f);
    }

    private void addVolumeRow(Table root, String text, float initialValue, VolumeSetter setter) {
        Label name = new Label(text, uiResources.getLabelStyle());
        name.setFontScale(uiResources.getBodyFontScale());

        Slider slider = new Slider(0f, 100f, 1f, false, uiResources.getSliderStyle());
        slider.setValue(initialValue * 100f);

        Label value = new Label(volumeText(slider.getValue()), uiResources.getLabelStyle());
        value.setFontScale(uiResources.getBodyFontScale());
        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setter.set(slider.getValue() / 100f);
                value.setText(volumeText(slider.getValue()));
            }
        });

        root.add(name).width(250f).left().padBottom(24f);
        root.add(slider).width(340f).height(36f).padLeft(20f).padRight(20f).padBottom(24f);
        root.add(value).width(90f).right().padBottom(24f).row();
    }

    private String volumeText(float value) {
        return Math.round(value) + "%";
    }

    private void returnToMenu() {
        if (returnToPausedGame) {
            Gdx.app.postRunnable(game::returnToPausedGame);
        } else {
            Gdx.app.postRunnable(game::showMainMenu);
        }
    }

    @Override
    public void show() {
        if (!returnToPausedGame) {
            game.getAudioManager().playMenuMusic();
        }
        Gdx.input.setInputProcessor(stage);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK)
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            returnToMenu();
            return;
        }

        backgroundRenderer.render();
        stage.act(Math.min(delta, 1f / 15f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        settings.save();
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundRenderer.dispose();
        uiResources.dispose();
    }

    private interface VolumeSetter {
        void set(float value);
    }
}
