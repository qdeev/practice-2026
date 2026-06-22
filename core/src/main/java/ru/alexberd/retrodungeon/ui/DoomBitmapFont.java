package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class DoomBitmapFont extends BitmapFont {
    private static final int SMALL_GLYPH_Y = 98;
    private static final int SMALL_GLYPH_HEIGHT = 8;
    private static final int LARGE_GLYPH_Y = 79;
    private static final int LARGE_GLYPH_HEIGHT = 15;

    private static final String PUNCTUATION = "!\"#$%&'()*+,-./";
    private static final int[] PUNCTUATION_STARTS = {11, 16, 24, 32, 40, 50, 59, 64, 72, 80, 88, 94, 99, 106, 111};
    private static final int[] PUNCTUATION_ENDS = {14, 22, 30, 38, 48, 57, 62, 70, 78, 86, 92, 97, 104, 109, 117};

    private static final String DIGITS_AND_SIGNS = "0123456789:;<=>?@";
    private static final int[] DIGIT_STARTS = {11, 20, 26, 35, 44, 52, 60, 69, 78, 87, 96, 101, 106, 112, 118, 124, 133};
    private static final int[] DIGIT_ENDS = {18, 24, 33, 42, 50, 58, 67, 76, 85, 94, 99, 104, 110, 116, 122, 131, 141};

    private static final String LETTERS_A_TO_S = "ABCDEFGHIJKLMNOPQRS";
    private static final int[] LETTERS_A_TO_S_STARTS = {11, 20, 29, 38, 47, 56, 65, 74, 83, 88, 97, 106, 115,
        125, 134, 143, 152, 161, 170};
    private static final int[] LETTERS_A_TO_S_ENDS = {18, 27, 36, 45, 54, 63, 72, 81, 86, 95, 104, 113, 123,
        132, 141, 150, 159, 168, 176};

    private static final String LETTERS_T_TO_UNDERSCORE = "TUVWXYZ[\\]^_`";
    private static final int[] LETTERS_T_TO_UNDERSCORE_STARTS = {11, 20, 29, 37, 47, 57, 66, 74, 80, 88, 94, 102, 111};
    private static final int[] LETTERS_T_TO_UNDERSCORE_ENDS = {18, 27, 35, 45, 55, 64, 72, 78, 86, 92, 100, 109, 114};

    private static final String LARGE_DIGITS = "-0123456789%";
    private static final int[] LARGE_DIGIT_STARTS = {10, 19, 34, 46, 61, 76, 91, 106, 121, 136, 151, 166};
    private static final int[] LARGE_DIGIT_ENDS = {16, 31, 43, 58, 73, 88, 103, 118, 133, 148, 163, 178};

    public DoomBitmapFont(Texture texture) {
        this(texture, false);
    }

    public DoomBitmapFont(Texture texture, boolean largeNumbers) {
        super(largeNumbers ? createLargeNumberData() : createSmallFontData(), new TextureRegion(texture), true);
    }

    private static BitmapFontData createSmallFontData() {
        BitmapFontData data = createData("Doom HUD", 9f, 8f, 5f);
        addGlyphRow(data, PUNCTUATION, PUNCTUATION_STARTS, PUNCTUATION_ENDS, SMALL_GLYPH_Y,
            SMALL_GLYPH_HEIGHT);
        addGlyphRow(data, DIGITS_AND_SIGNS, DIGIT_STARTS, DIGIT_ENDS, 108, SMALL_GLYPH_HEIGHT);
        addGlyphRow(data, LETTERS_A_TO_S, LETTERS_A_TO_S_STARTS, LETTERS_A_TO_S_ENDS, 117,
            SMALL_GLYPH_HEIGHT);
        addGlyphRow(data, LETTERS_T_TO_UNDERSCORE, LETTERS_T_TO_UNDERSCORE_STARTS,
            LETTERS_T_TO_UNDERSCORE_ENDS, 125, SMALL_GLYPH_HEIGHT);

        for (char letter = 'A'; letter <= 'Z'; letter++) {
            Glyph uppercase = data.getGlyph(letter);
            addGlyph(data, Character.toLowerCase(letter), uppercase.srcX, uppercase.srcY, uppercase.width,
                uppercase.height, uppercase.xadvance);
        }
        addSpace(data, 5);
        data.missingGlyph = data.getGlyph('?');
        return data;
    }

    private static BitmapFontData createLargeNumberData() {
        BitmapFontData data = createData("Doom HUD Numbers", 16f, 15f, 7f);
        addGlyphRow(data, LARGE_DIGITS, LARGE_DIGIT_STARTS, LARGE_DIGIT_ENDS, LARGE_GLYPH_Y,
            LARGE_GLYPH_HEIGHT);
        addSpace(data, 7);
        data.missingGlyph = data.getGlyph('-');
        return data;
    }

    private static BitmapFontData createData(String name, float lineHeight, float capHeight,
                                             float spaceXadvance) {
        BitmapFontData data = new BitmapFontData();
        data.name = name;
        data.lineHeight = lineHeight;
        data.capHeight = capHeight;
        data.xHeight = capHeight;
        data.ascent = -capHeight * 0.5f;
        data.descent = 0f;
        data.down = -lineHeight;
        data.spaceXadvance = spaceXadvance;
        return data;
    }

    private static void addGlyphRow(BitmapFontData data, String characters, int[] starts, int[] ends, int y,
                                    int height) {
        if (characters.length() != starts.length || starts.length != ends.length) {
            throw new IllegalArgumentException("Glyph row definition has mismatched lengths.");
        }

        for (int index = 0; index < characters.length(); index++) {
            int width = ends[index] - starts[index] + 1;
            addGlyph(data, characters.charAt(index), starts[index], y, width, height, width + 1);
        }
    }

    private static void addSpace(BitmapFontData data, int xadvance) {
        Glyph space = new Glyph();
        space.id = ' ';
        space.xadvance = xadvance;
        data.setGlyph(' ', space);
    }

    private static void addGlyph(BitmapFontData data, char character, int x, int y, int width, int height,
                                 int xadvance) {
        Glyph glyph = new Glyph();
        glyph.id = character;
        glyph.srcX = x;
        glyph.srcY = y;
        glyph.width = width;
        glyph.height = height;
        glyph.yoffset = -height / 2;
        glyph.xadvance = xadvance;
        glyph.page = 0;
        data.setGlyph(character, glyph);
    }
}
