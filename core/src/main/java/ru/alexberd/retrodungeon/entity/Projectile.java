package ru.alexberd.retrodungeon.entity;

public class Projectile {
    private final ProjectileDefinition definition;
    private final float directionX;
    private final float directionY;
    private float x;
    private float y;
    private float lifetime;
    private float animationTime;
    private float impactAnimationTime;
    private float traveledDistance;
    private boolean active = true;
    private boolean exploding;

    public Projectile(ProjectileDefinition definition, float x, float y, float directionX, float directionY) {
        this.definition = definition;
        this.x = x;
        this.y = y;
        this.directionX = directionX;
        this.directionY = directionY;
        lifetime = definition.getLifetime();
    }

    public ProjectileDefinition getDefinition() {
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

    public void deactivate() {
        active = false;
    }

    public void update(float delta) {
        if (exploding) {
            impactAnimationTime += delta;
            return;
        }

        lifetime -= delta;
        if (lifetime <= 0f) {
            startImpact();
            return;
        }

        float step = definition.getSpeed() * delta;
        x += directionX * step;
        y += directionY * step;
        traveledDistance += step;
        if (traveledDistance >= definition.getMaxDistance()) {
            startImpact();
            return;
        }
        animationTime += delta;
    }

    public float getAnimationTime() {
        return animationTime;
    }

    public boolean isExploding() {
        return exploding;
    }

    public float getImpactAnimationTime() {
        return impactAnimationTime;
    }

    public boolean isImpactFinished(float frameDuration) {
        return exploding && impactAnimationTime >= definition.getImpactFramePaths().length * frameDuration;
    }

    public void startImpact() {
        if (exploding) {
            return;
        }
        if (definition.getImpactFramePaths().length == 0) {
            active = false;
            return;
        }
        exploding = true;
        impactAnimationTime = 0f;
    }
}
