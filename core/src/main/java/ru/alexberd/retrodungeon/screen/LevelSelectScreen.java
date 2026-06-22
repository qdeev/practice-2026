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

public class LevelSelectScreen extends ScreenAdapter {
    private static final float VIRTUAL_WIDTH = 960f;
    private static final float VIRTUAL_HEIGHT = 540f;
    private static final float BUTTON_WIDTH = 330f;
    private static final float BUTTON_HEIGHT = 62f;

    private final MyGdxGame game;
    private final Stage stage;
    private final MenuBackgroundRenderer backgroundRenderer;
    private final MenuUiResources uiResources;

    public LevelSelectScreen(MyGdxGame game) {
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

        Label title = new Label("SELECT LEVEL", uiResources.getLabelStyle());
        title.setFontScale(uiResources.getTitleFontScale());
        root.add(title).padBottom(48f).row();

        TextButton level01 = createButton("Level 01");
        level01.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::startNewGame);
            }
        });
        addButton(root, level01);

        TextButton level02 = createButton("Level 02");
        level02.setDisabled(true);
        addButton(root, level02);

        TextButton level03 = createButton("Level 03");
        level03.setDisabled(true);
        root.add(level03).width(BUTTON_WIDTH).height(BUTTON_HEIGHT).row();
    }

    private TextButton createButton(String text) {
        return new TextButton(text, uiResources.getButtonStyle());
    }

    private void addButton(Table root, TextButton button) {
        root.add(button).width(BUTTON_WIDTH).height(BUTTON_HEIGHT).padBottom(16f).row();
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
