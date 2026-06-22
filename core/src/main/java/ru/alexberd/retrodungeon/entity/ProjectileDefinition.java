package ru.alexberd.retrodungeon.entity;

public class ProjectileDefinition {
    private final String id;
    private final int damage;
    private final float speed;
    private final float collisionRadius;
    private final float lifetime;
    private final float maxDistance;
    private final float widthScale;
    private final float heightScale;
    private final float red;
    private final float green;
    private final float blue;
    private final String[] framePaths;
    private final String[] impactFramePaths;

    public ProjectileDefinition(String id, int damage, float speed, float collisionRadius, float lifetime,
                                float widthScale, float heightScale, float red, float green, float blue,
                                String[] framePaths) {
        this(id, damage, speed, collisionRadius, lifetime, speed * lifetime, widthScale, heightScale, red, green,
            blue, framePaths, new String[0]);
    }

    public ProjectileDefinition(String id, int damage, float speed, float collisionRadius, float lifetime,
                                float maxDistance, float widthScale, float heightScale, float red, float green,
                                float blue, String[] framePaths) {
        this(id, damage, speed, collisionRadius, lifetime, maxDistance, widthScale, heightScale, red, green, blue,
            framePaths, new String[0]);
    }

    public ProjectileDefinition(String id, int damage, float speed, float collisionRadius, float lifetime,
                                float maxDistance, float widthScale, float heightScale, float red, float green,
                                float blue, String[] framePaths, String[] impactFramePaths) {
        this.id = id;
        this.damage = damage;
        this.speed = speed;
        this.collisionRadius = collisionRadius;
        this.lifetime = lifetime;
        this.maxDistance = maxDistance;
        this.widthScale = widthScale;
        this.heightScale = heightScale;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.framePaths = framePaths;
        this.impactFramePaths = impactFramePaths;
    }

    public String getId() {
        return id;
    }

    public int getDamage() {
        return damage;
    }

    public float getSpeed() {
        return speed;
    }

    public float getCollisionRadius() {
        return collisionRadius;
    }

    public float getLifetime() {
        return lifetime;
    }

    public float getMaxDistance() {
        return maxDistance;
    }

    public float getWidthScale() {
        return widthScale;
    }

    public float getHeightScale() {
        return heightScale;
    }

    public float getRed() {
        return red;
    }

    public float getGreen() {
        return green;
    }

    public float getBlue() {
        return blue;
    }

    public String[] getFramePaths() {
        return framePaths;
    }

    public String[] getImpactFramePaths() {
        return impactFramePaths;
    }
}
