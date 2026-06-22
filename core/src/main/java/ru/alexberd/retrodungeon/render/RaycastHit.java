package ru.alexberd.retrodungeon.render;

import ru.alexberd.retrodungeon.world.Tile;
import ru.alexberd.retrodungeon.world.WallDefinition;
import ru.alexberd.retrodungeon.world.WallDefinitions;

public class RaycastHit {
    private final float distance;
    private final int mapX;
    private final int mapY;
    private final boolean verticalSide;
    private final Tile tile;
    private final WallDefinition wallDefinition;
    private final float wallX;

    public RaycastHit(float distance, int mapX, int mapY, boolean verticalSide, Tile tile) {
        this(distance, mapX, mapY, verticalSide, tile, WallDefinitions.defaultWall(), 0f);
    }

    public RaycastHit(float distance, int mapX, int mapY, boolean verticalSide, Tile tile,
                      WallDefinition wallDefinition, float wallX) {
        this.distance = distance;
        this.mapX = mapX;
        this.mapY = mapY;
        this.verticalSide = verticalSide;
        this.tile = tile;
        this.wallDefinition = wallDefinition;
        this.wallX = wallX;
    }

    public float getDistance() {
        return distance;
    }

    public int getMapX() {
        return mapX;
    }

    public int getMapY() {
        return mapY;
    }

    public boolean isVerticalSide() {
        return verticalSide;
    }

    public Tile getTile() {
        return tile;
    }

    public WallDefinition getWallDefinition() {
        return wallDefinition;
    }

    public float getWallX() {
        return wallX;
    }
}
