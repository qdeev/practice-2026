package ru.alexberd.retrodungeon.world;

public class FloorCeilingDefinition {
    private final String id;
    private final String floorTexturePath;
    private final String ceilingTexturePath;
    private final float floorFallbackRed;
    private final float floorFallbackGreen;
    private final float floorFallbackBlue;
    private final float ceilingFallbackRed;
    private final float ceilingFallbackGreen;
    private final float ceilingFallbackBlue;

    public FloorCeilingDefinition(String id, String floorTexturePath, String ceilingTexturePath,
                                  float floorFallbackRed, float floorFallbackGreen, float floorFallbackBlue,
                                  float ceilingFallbackRed, float ceilingFallbackGreen, float ceilingFallbackBlue) {
        this.id = id;
        this.floorTexturePath = floorTexturePath;
        this.ceilingTexturePath = ceilingTexturePath;
        this.floorFallbackRed = floorFallbackRed;
        this.floorFallbackGreen = floorFallbackGreen;
        this.floorFallbackBlue = floorFallbackBlue;
        this.ceilingFallbackRed = ceilingFallbackRed;
        this.ceilingFallbackGreen = ceilingFallbackGreen;
        this.ceilingFallbackBlue = ceilingFallbackBlue;
    }

    public String getId() {
        return id;
    }

    public String getFloorTexturePath() {
        return floorTexturePath;
    }

    public String getCeilingTexturePath() {
        return ceilingTexturePath;
    }

    public float getFloorFallbackRed() {
        return floorFallbackRed;
    }

    public float getFloorFallbackGreen() {
        return floorFallbackGreen;
    }

    public float getFloorFallbackBlue() {
        return floorFallbackBlue;
    }

    public float getCeilingFallbackRed() {
        return ceilingFallbackRed;
    }

    public float getCeilingFallbackGreen() {
        return ceilingFallbackGreen;
    }

    public float getCeilingFallbackBlue() {
        return ceilingFallbackBlue;
    }
}
