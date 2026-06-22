package ru.alexberd.retrodungeon.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import ru.alexberd.retrodungeon.MyGdxGame;
import ru.alexberd.retrodungeon.ui.MenuBackgroundRenderer;
import ru.alexberd.retrodungeon.ui.MenuUiResources;

public class MainMenuScreen extends ScreenAdapter {
    private static final float VIRTUAL_WIDTH = 960f;
    private static final float VIRTUAL_HEIGHT = 540f;

    private final MyGdxGame game;
    private final Stage stage;
    private final MenuBackgroundRenderer backgroundRenderer;
    private final MenuUiResources uiResources;

    public MainMenuScreen(MyGdxGame game) {
        this.game = game;
        stage = new Stage(new ExtendViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));
        backgroundRenderer = new MenuBackgroundRenderer();
        uiResources = new MenuUiResources();
        buildUi();
    }

    private void buildUi() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();
        stage.addActor(root);

        Label title = new Label("RETRODUNGEON", uiResources.getLabelStyle());
        title.setFontScale(uiResources.getTitleFontScale());
        root.add(title).padBottom(58f).row();

        TextButton newGame = createButton("New Game");
        newGame.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::showLevelSelect);
            }
        });
        root.add(newGame).width(330f).height(62f).padBottom(16f).row();

        TextButton options = createButton("Options");
        options.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::showOptions);
            }
        });
        root.add(options).width(330f).height(62f).padBottom(16f).row();

        TextButton quitGame = createButton("Quit Game");
        quitGame.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        root.add(quitGame).width(330f).height(62f).row();
    }

    private TextButton createButton(String text) {
        return new TextButton(text, uiResources.getButtonStyle());
    }

    @Override
    public void show() {
        game.getAudioManager().playMenuMusic();
        Gdx.input.setInputProcessor(stage);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK)
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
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
}
