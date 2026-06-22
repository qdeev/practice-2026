package ru.alexberd.retrodungeon.entity;

public class EnemySpawn {
    private final EnemyDefinition definition;
    private final float x;
    private final float y;

    public EnemySpawn(EnemyDefinition definition, float x, float y) {
        this.definition = definition;
        this.x = x;
        this.y = y;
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
}
