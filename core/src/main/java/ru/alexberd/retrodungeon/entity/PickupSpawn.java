package ru.alexberd.retrodungeon.entity;

public class PickupSpawn {
    private final PickupDefinition definition;
    private final float x;
    private final float y;

    public PickupSpawn(PickupDefinition definition, float x, float y) {
        this.definition = definition;
        this.x = x;
        this.y = y;
    }

    public PickupDefinition getDefinition() {
        return definition;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
