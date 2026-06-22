package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.GdxRuntimeException;

public class DoomHudAssets implements Disposable {
    private static final String SHEET_PATH = "textures/ui/doom_hud_sheet.png";
    private static final int STATUS_PANEL_Y = 23;
    private static final int STATUS_PANEL_HEIGHT = 32;
    private static final int FACE_START_Y = 22;
    private static final int FACE_HEIGHT = 31;
    private static final int FACE_ROW_STEP = 32;
    private static final int FACE_PAIN_LEVELS = 5;
    private static final int[] FACE_COLUMN_X = {379, 404, 429, 454, 479, 504, 529, 556};
    private static final int[] FACE_COLUMN_WIDTH = {24, 24, 24, 24, 24, 24, 26, 26};

    private final Texture texture;
    private final BitmapFont font;
    private final BitmapFont largeNumberFont;

    public DoomHudAssets() {
        Pixmap source = new Pixmap(Gdx.files.internal(SHEET_PATH));
        Pixmap transparentSheet = createTransparentSheet(source);
        source.dispose();

        texture = new Texture(transparentSheet);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        transparentSheet.dispose();

        font = new DoomBitmapFont(texture);
        largeNumberFont = new DoomBitmapFont(texture, true);
        validateFont(font);
    }

    public BitmapFont getFont() {
        return font;
    }

    public BitmapFont getLargeNumberFont() {
        return largeNumberFont;
    }

    public TextureRegion region(int x, int y, int width, int height) {
        return new TextureRegion(texture, x, y, width, height);
    }

    public TextureRegion ammoPanel() {
        return region(10, STATUS_PANEL_Y, 46, STATUS_PANEL_HEIGHT);
    }

    public TextureRegion healthPanel() {
        return region(58, STATUS_PANEL_Y, 55, STATUS_PANEL_HEIGHT);
    }

    public TextureRegion armorPanel() {
        return region(189, STATUS_PANEL_Y, 56, STATUS_PANEL_HEIGHT);
    }

    public TextureRegion facePanel() {
        return region(154, STATUS_PANEL_Y + 1, 34, STATUS_PANEL_HEIGHT - 1);
    }

    public TextureRegion faceFrame(int painLevel, DoomFaceExpression expression) {
        if (painLevel < 0 || painLevel >= FACE_PAIN_LEVELS) {
            throw new IllegalArgumentException("Doom face pain level must be from 0 to 4: " + painLevel);
        }
        int column = expression.getColumn();
        int x = FACE_COLUMN_X[column];
        int y = FACE_START_Y + painLevel * FACE_ROW_STEP;
        return region(x, y, FACE_COLUMN_WIDTH[column], FACE_HEIGHT);
    }

    public TextureRegion deadFace() {
        return region(FACE_COLUMN_X[0], FACE_START_Y + FACE_PAIN_LEVELS * FACE_ROW_STEP,
            FACE_COLUMN_WIDTH[0], FACE_HEIGHT);
    }

    public TextureRegion godFace() {
        return region(FACE_COLUMN_X[1], FACE_START_Y + FACE_PAIN_LEVELS * FACE_ROW_STEP,
            FACE_COLUMN_WIDTH[1], FACE_HEIGHT);
    }

    private Pixmap createTransparentSheet(Pixmap source) {
        Pixmap result = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        result.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int color = source.getPixel(x, y);
                int red = color >>> 24 & 0xff;
                int green = color >>> 16 & 0xff;
                int blue = color >>> 8 & 0xff;
                if (red == 0 && green == blue && (green == 64 || green == 127 || green == 255)) {
                    result.drawPixel(x, y, 0x00000000);
                } else {
                    result.drawPixel(x, y, color);
                }
            }
        }
        return result;
    }

    private void validateFont(BitmapFont bitmapFont) {
        String[] requiredTexts = {
            "PLAY",
            "SETTINGS",
            "EXIT",
            "MASTER VOLUME",
            "MUSIC VOLUME",
            "SFX VOLUME"
        };
        for (String text : requiredTexts) {
            for (int index = 0; index < text.length(); index++) {
                char character = text.charAt(index);
                if (bitmapFont.getData().getGlyph(character) == null) {
                    throw new GdxRuntimeException("Doom HUD font has no glyph for: " + character);
                }
            }
        }
    }

    @Override
    public void dispose() {
        font.dispose();
        largeNumberFont.dispose();
        texture.dispose();
    }
}
