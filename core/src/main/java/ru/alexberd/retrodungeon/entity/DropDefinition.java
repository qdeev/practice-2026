package ru.alexberd.retrodungeon.entity;

public class DropDefinition {
    private final PickupDefinition pickupDefinition;
    private final float chance;

    public DropDefinition(PickupDefinition pickupDefinition, float chance) {
        this.pickupDefinition = pickupDefinition;
        this.chance = chance;
    }

    public PickupDefinition getPickupDefinition() {
        return pickupDefinition;
    }

    public float getChance() {
        return chance;
    }
}
