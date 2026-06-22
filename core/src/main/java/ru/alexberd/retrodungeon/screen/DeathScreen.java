package ru.alexberd.retrodungeon.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import ru.alexberd.retrodungeon.MyGdxGame;
import ru.alexberd.retrodungeon.ui.MenuBackgroundRenderer;
import ru.alexberd.retrodungeon.ui.MenuUiResources;

public class DeathScreen extends ScreenAdapter {
    private static final String BACKGROUND_PATH = "textures/ui/death_background.png";
    private static final float VIRTUAL_WIDTH = 960f;
    private static final float VIRTUAL_HEIGHT = 540f;

    private final MyGdxGame game;
    private final Stage stage;
    private final MenuBackgroundRenderer backgroundRenderer;
    private final MenuUiResources uiResources;

    public DeathScreen(MyGdxGame game) {
        this.game = game;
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

        Label title = new Label("YOU DIED", uiResources.getLabelStyle());
        title.setFontScale(uiResources.getTitleFontScale());
        root.add(title).padBottom(58f).row();

        TextButton retry = new TextButton("Retry", uiResources.getButtonStyle());
        retry.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::startNewGame);
            }
        });
        root.add(retry).width(330f).height(62f).padBottom(16f).row();

        TextButton mainMenu = new TextButton("Main Menu", uiResources.getButtonStyle());
        mainMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::showMainMenu);
            }
        });
        root.add(mainMenu).width(330f).height(62f).row();
    }

    @Override
    public void show() {
        game.getAudioManager().playDeathScreenMusic();
        Gdx.input.setInputProcessor(stage);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.postRunnable(game::showMainMenu);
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
