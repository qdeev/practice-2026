package ru.alexberd.retrodungeon.entity;

public class Enemy {
    private final EnemyDefinition definition;
    private float x;
    private float y;
    private int health;
    private float attackCooldown;
    private float animationTime;
    private float attackAnimationTime;
    private float deathAnimationTime;
    private boolean alerted;
    private boolean dying;
    private boolean active = true;
    private boolean activeSoundPlayed;
    private boolean attackAnimating;
    private boolean moving;
    private boolean pendingMeleeAttack;
    private boolean dropRolled;
    private boolean hasLastKnownPlayerPosition;
    private int lastKnownPlayerTileX;
    private int lastKnownPlayerTileY;

    public Enemy(EnemyDefinition definition, float x, float y) {
        this.definition = definition;
        this.x = x;
        this.y = y;
        health = definition.getMaxHealth();
    }

    public EnemyDefinition getDefinition() {
        return definition;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public int getHealth() {
        return health;
    }

    public float getHealthRatio() {
        return health / (float) definition.getMaxHealth();
    }

    public boolean isAlive() {
        return health > 0;
    }

    public boolean isDying() {
        return dying;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isAlerted() {
        return alerted;
    }

    public void setAlerted(boolean alerted) {
        this.alerted = alerted;
    }

    public float getAttackCooldown() {
        return attackCooldown;
    }

    public void setAttackCooldown(float attackCooldown) {
        this.attackCooldown = Math.max(0f, attackCooldown);
    }

    public float getAnimationTime() {
        return animationTime;
    }

    public void updateAnimation(float delta) {
        if (dying) {
            deathAnimationTime += delta;
        } else {
            animationTime += delta;
            if (attackAnimating) {
                attackAnimationTime += delta;
            }
        }
    }

    public boolean isAttackAnimating() {
        return attackAnimating;
    }

    public float getAttackAnimationTime() {
        return attackAnimationTime;
    }

    public void playAttackAnimation() {
        attackAnimating = true;
        attackAnimationTime = 0f;
    }

    public void finishAttackAnimation() {
        attackAnimating = false;
        attackAnimationTime = 0f;
    }

    public boolean isMoving() {
        return moving;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    public boolean hasPendingMeleeAttack() {
        return pendingMeleeAttack;
    }

    public void queueMeleeAttack() {
        pendingMeleeAttack = true;
    }

    public void clearPendingMeleeAttack() {
        pendingMeleeAttack = false;
    }

    public boolean hasDropRolled() {
        return dropRolled;
    }

    public void setDropRolled(boolean dropRolled) {
        this.dropRolled = dropRolled;
    }

    public boolean hasLastKnownPlayerPosition() {
        return hasLastKnownPlayerPosition;
    }

    public int getLastKnownPlayerTileX() {
        return lastKnownPlayerTileX;
    }

    public int getLastKnownPlayerTileY() {
        return lastKnownPlayerTileY;
    }

    public void rememberPlayerTile(int tileX, int tileY) {
        hasLastKnownPlayerPosition = true;
        lastKnownPlayerTileX = tileX;
        lastKnownPlayerTileY = tileY;
    }

    public void clearLastKnownPlayerPosition() {
        hasLastKnownPlayerPosition = false;
    }

    public float getDeathAnimationTime() {
        return deathAnimationTime;
    }

    public boolean hasActiveSoundPlayed() {
        return activeSoundPlayed;
    }

    public void setActiveSoundPlayed(boolean activeSoundPlayed) {
        this.activeSoundPlayed = activeSoundPlayed;
    }

    public void damage(int amount) {
        health = Math.max(0, health - amount);
        if (health == 0 && !dying) {
            dying = true;
            moving = false;
            attackAnimating = false;
            pendingMeleeAttack = false;
            deathAnimationTime = 0f;
        }
    }

    public void finishDeath() {
        active = false;
    }
}
