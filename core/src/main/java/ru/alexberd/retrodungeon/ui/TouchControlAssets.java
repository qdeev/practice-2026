package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

/**
 * Загружает текстуры мобильного управления.
 *
 * <p>Сгенерированные PNG используют пурпурный фон вместо alpha-канала, поэтому при
 * загрузке фон удаляется и текстуры уменьшаются до рабочего размера.</p>
 */
public class TouchControlAssets implements Disposable {
    private static final int CIRCLE_SIZE = 256;
    private static final String CONTROLS_PATH = "textures/ui/controls/";

    private final Texture stickBase;
    private final Texture stickKnob;
    private final Texture fireButton;
    private final Texture switchButton;
    private final Texture pauseButton;

    public TouchControlAssets() {
        stickBase = loadControlTexture("joystick_base.png", false);
        stickKnob = loadControlTexture("joystick_knob.png", false);
        fireButton = loadControlTexture("fire_button.png", false);
        switchButton = loadControlTexture("switch_weapon_button.png", false);
        pauseButton = loadControlTexture("pause_button.png", true);
    }

    public Texture getStickBase() {
        return stickBase;
    }

    public Texture getStickKnob() {
        return stickKnob;
    }

    public Texture getFireButton() {
        return fireButton;
    }

    public Texture getSwitchButton() {
        return switchButton;
    }

    public Texture getPauseButton() {
        return pauseButton;
    }

    private Texture loadControlTexture(String fileName, boolean trimBackground) {
        Pixmap source = new Pixmap(Gdx.files.internal(CONTROLS_PATH + fileName));
        Pixmap keyed = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        keyed.setBlending(Pixmap.Blending.None);
        int minX = source.getWidth();
        int minY = source.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getPixel(x, y);
                boolean background = isMagentaBackground(pixel);
                // Генератор сделал фон не строго #FF00FF, поэтому используем допуск
                // по оттенку, а не точное сравнение одного цвета.
                keyed.drawPixel(x, y, background ? pixel & 0xffffff00 : pixel | 0x000000ff);
                if (!background) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        int sourceX = trimBackground && maxX >= minX ? minX : 0;
        int sourceY = trimBackground && maxY >= minY ? minY : 0;
        int sourceWidth = trimBackground && maxX >= minX ? maxX - minX + 1 : keyed.getWidth();
        int sourceHeight = trimBackground && maxY >= minY ? maxY - minY + 1 : keyed.getHeight();
        Pixmap scaled = new Pixmap(CIRCLE_SIZE, CIRCLE_SIZE, Pixmap.Format.RGBA8888);
        scaled.setBlending(Pixmap.Blending.None);
        scaled.setFilter(Pixmap.Filter.BiLinear);
        scaled.drawPixmap(keyed, sourceX, sourceY, sourceWidth, sourceHeight, 0, 0, CIRCLE_SIZE, CIRCLE_SIZE);

        source.dispose();
        keyed.dispose();
        return texture(scaled);
    }

    private boolean isMagentaBackground(int pixel) {
        int red = pixel >>> 24 & 0xff;
        int green = pixel >>> 16 & 0xff;
        int blue = pixel >>> 8 & 0xff;
        return red >= 170 && green <= 100 && blue >= 170 && Math.abs(red - blue) <= 70;
    }

    private Texture texture(Pixmap pixmap) {
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void dispose() {
        stickBase.dispose();
        stickKnob.dispose();
        fireButton.dispose();
        switchButton.dispose();
        pauseButton.dispose();
    }
}
