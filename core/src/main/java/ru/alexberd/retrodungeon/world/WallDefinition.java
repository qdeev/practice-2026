package ru.alexberd.retrodungeon.world;

public class WallDefinition {
    private final String id;
    private final char mapSymbol;
    private final String texturePath;
    private final float fallbackRed;
    private final float fallbackGreen;
    private final float fallbackBlue;

    public WallDefinition(String id, char mapSymbol, String texturePath, float fallbackRed, float fallbackGreen,
                          float fallbackBlue) {
        this.id = id;
        this.mapSymbol = mapSymbol;
        this.texturePath = texturePath;
        this.fallbackRed = fallbackRed;
        this.fallbackGreen = fallbackGreen;
        this.fallbackBlue = fallbackBlue;
    }

    public String getId() {
        return id;
    }

    public char getMapSymbol() {
        return mapSymbol;
    }

    public String getTexturePath() {
        return texturePath;
    }

    public float getFallbackRed() {
        return fallbackRed;
    }

    public float getFallbackGreen() {
        return fallbackGreen;
    }

    public float getFallbackBlue() {
        return fallbackBlue;
    }
}
