package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

public class MenuBackgroundRenderer implements Disposable {
    private static final String BACKGROUND_PATH = "textures/ui/main_background.png";

    private final SpriteBatch batch;
    private final Texture background;

    public MenuBackgroundRenderer() {
        this(BACKGROUND_PATH);
    }

    public MenuBackgroundRenderer(String backgroundPath) {
        batch = new SpriteBatch();
        background = Gdx.files.internal(backgroundPath).exists() ? new Texture(backgroundPath) : null;
        if (background != null) {
            background.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
    }

    public void render() {
        ScreenUtils.clear(0.025f, 0.022f, 0.024f, 1f);
        if (background == null) {
            return;
        }

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float scale = Math.max(screenWidth / background.getWidth(), screenHeight / background.getHeight());
        float drawWidth = background.getWidth() * scale;
        float drawHeight = background.getHeight() * scale;

        batch.getProjectionMatrix().setToOrtho2D(0f, 0f, screenWidth, screenHeight);
        batch.begin();
        batch.setColor(0.72f, 0.72f, 0.72f, 1f);
        batch.draw(background, (screenWidth - drawWidth) * 0.5f, (screenHeight - drawHeight) * 0.5f,
            drawWidth, drawHeight);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        if (background != null) {
            background.dispose();
        }
    }
}
