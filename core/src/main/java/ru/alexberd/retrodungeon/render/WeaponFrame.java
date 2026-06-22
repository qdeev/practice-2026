package ru.alexberd.retrodungeon.render;

public class WeaponFrame {
    private final String path;
    private final float offsetX;
    private final float offsetY;

    public WeaponFrame(String path) {
        this(path, 0f, 0f);
    }

    public WeaponFrame(String path, float offsetX, float offsetY) {
        this.path = path;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public String getPath() {
        return path;
    }

    public float getOffsetX() {
        return offsetX;
    }

    public float getOffsetY() {
        return offsetY;
    }
}
