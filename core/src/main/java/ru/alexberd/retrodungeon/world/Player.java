package ru.alexberd.retrodungeon.world;

public class Player {
    private static final float DEFAULT_MOVE_SPEED = 3.2f;
    private static final float DEFAULT_ROTATION_SPEED = 2.4f;
    private static final int MAX_HEALTH = 100;
    private static final int MAX_ARMOR = 100;

    private float x;
    private float y;
    private float angle;
    private int health = MAX_HEALTH;
    private int armor;
    private int damageEventId;
    private int lastDamageAmount;
    private float lastDamageSourceX;
    private float lastDamageSourceY;
    private boolean hasDamageSource;
    private int pickupEventId;

    public Player(float x, float y, float angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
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

    public float getAngle() {
        return angle;
    }

    public void rotate(float amount) {
        angle += amount;
    }

    public float getMoveSpeed() {
        return DEFAULT_MOVE_SPEED;
    }

    public float getRotationSpeed() {
        return DEFAULT_ROTATION_SPEED;
    }

    public int getHealth() {
        return health;
    }

    public void damage(int amount) {
        damage(amount, Float.NaN, Float.NaN);
    }

    public void damage(int amount, float sourceX, float sourceY) {
        int previousHealth = health;
        int absorbed = Math.min(armor, amount / 2);
        armor -= absorbed;
        health = Math.max(0, health - amount + absorbed);
        if (health < previousHealth) {
            damageEventId++;
            lastDamageAmount = previousHealth - health;
            hasDamageSource = !Float.isNaN(sourceX) && !Float.isNaN(sourceY);
            lastDamageSourceX = sourceX;
            lastDamageSourceY = sourceY;
        }
    }

    public int getDamageEventId() {
        return damageEventId;
    }

    public int getLastDamageAmount() {
        return lastDamageAmount;
    }

    public boolean hasDamageSource() {
        return hasDamageSource;
    }

    public float getLastDamageSourceX() {
        return lastDamageSourceX;
    }

    public float getLastDamageSourceY() {
        return lastDamageSourceY;
    }

    public void registerPickup() {
        pickupEventId++;
    }

    public int getPickupEventId() {
        return pickupEventId;
    }

    public boolean heal(int amount) {
        if (health >= MAX_HEALTH) {
            return false;
        }
        health = Math.min(MAX_HEALTH, health + amount);
        return true;
    }

    public int getArmor() {
        return armor;
    }

    public boolean addArmor(int amount) {
        if (armor >= MAX_ARMOR) {
            return false;
        }
        armor = Math.min(MAX_ARMOR, armor + amount);
        return true;
    }
}
