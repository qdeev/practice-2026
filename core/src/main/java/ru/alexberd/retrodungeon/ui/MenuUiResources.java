package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

public class MenuUiResources implements Disposable {
    private static final float TITLE_FONT_SCALE = 4f;
    private static final float BODY_FONT_SCALE = 2.35f;
    private final DoomHudAssets doomHudAssets;
    private final Array<Texture> generatedTextures;
    private final Label.LabelStyle labelStyle;
    private final TextButton.TextButtonStyle buttonStyle;
    private final Slider.SliderStyle sliderStyle;

    public MenuUiResources() {
        doomHudAssets = new DoomHudAssets();
        doomHudAssets.getFont().getData().setScale(3f);
        generatedTextures = new Array<>();

        labelStyle = new Label.LabelStyle(doomHudAssets.getFont(), Color.WHITE);

        buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = doomHudAssets.getFont();
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = new Color(1f, 0.82f, 0.82f, 1f);
        buttonStyle.downFontColor = new Color(0.72f, 0.72f, 0.72f, 1f);
        buttonStyle.disabledFontColor = new Color(0.48f, 0.48f, 0.48f, 1f);
        buttonStyle.over = drawable(0.12f, 0.08f, 0.08f, 0.72f, 4, 4);
        buttonStyle.down = drawable(0.025f, 0.02f, 0.022f, 0.9f, 4, 4);

        sliderStyle = new Slider.SliderStyle();
        sliderStyle.background = drawable(0.18f, 0.18f, 0.18f, 1f, 8, 8);
        sliderStyle.knob = drawable(0.75f, 0.08f, 0.055f, 1f, 18, 28);
        sliderStyle.knobOver = drawable(1f, 0.12f, 0.07f, 1f, 20, 30);
        sliderStyle.knobDown = drawable(0.52f, 0.04f, 0.03f, 1f, 20, 30);
    }

    public Label.LabelStyle getLabelStyle() {
        return labelStyle;
    }

    public TextButton.TextButtonStyle getButtonStyle() {
        return buttonStyle;
    }

    public float getTitleFontScale() {
        return TITLE_FONT_SCALE;
    }

    public float getBodyFontScale() {
        return BODY_FONT_SCALE;
    }

    public Slider.SliderStyle getSliderStyle() {
        return sliderStyle;
    }

    private TextureRegionDrawable drawable(float red, float green, float blue, float alpha, int width, int height) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(red, green, blue, alpha);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();
        generatedTextures.add(texture);
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    @Override
    public void dispose() {
        doomHudAssets.dispose();
        for (Texture texture : generatedTextures) {
            texture.dispose();
        }
    }
}
