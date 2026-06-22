package ru.alexberd.retrodungeon.entity;

public class PickupDefinition {
    private final String id;
    private final char mapSymbol;
    private final PickupType type;
    private final int amount;
    private final float pickupRadius;
    private final String texturePath;
    private final float widthScale;
    private final float heightScale;
    private final WeaponDefinition weaponDefinition;

    public PickupDefinition(String id, char mapSymbol, PickupType type, int amount, float pickupRadius,
                            String texturePath, float widthScale, float heightScale) {
        this(id, mapSymbol, type, amount, pickupRadius, texturePath, widthScale, heightScale, null);
    }

    public PickupDefinition(String id, char mapSymbol, PickupType type, int amount, float pickupRadius,
                            String texturePath, float widthScale, float heightScale,
                            WeaponDefinition weaponDefinition) {
        this.id = id;
        this.mapSymbol = mapSymbol;
        this.type = type;
        this.amount = amount;
        this.pickupRadius = pickupRadius;
        this.texturePath = texturePath;
        this.widthScale = widthScale;
        this.heightScale = heightScale;
        this.weaponDefinition = weaponDefinition;
    }

    public String getId() {
        return id;
    }

    public char getMapSymbol() {
        return mapSymbol;
    }

    public PickupType getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public float getPickupRadius() {
        return pickupRadius;
    }

    public String getTexturePath() {
        return texturePath;
    }

    public float getWidthScale() {
        return widthScale;
    }

    public float getHeightScale() {
        return heightScale;
    }

    public WeaponDefinition getWeaponDefinition() {
        return weaponDefinition;
    }
}
