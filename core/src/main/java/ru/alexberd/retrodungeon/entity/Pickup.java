package ru.alexberd.retrodungeon.entity;

public class Pickup {
    private final PickupDefinition definition;
    private final float x;
    private final float y;
    private boolean active = true;

    public Pickup(PickupDefinition definition, float x, float y) {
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

    public boolean isActive() {
        return active;
    }

    public void collect() {
        active = false;
    }
}
