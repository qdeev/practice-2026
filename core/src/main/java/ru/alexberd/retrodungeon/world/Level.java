package ru.alexberd.retrodungeon.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import ru.alexberd.retrodungeon.entity.EnemySpawn;
import ru.alexberd.retrodungeon.entity.PickupSpawn;

public class Level {
    private final int width;
    private final int height;
    private final Tile[][] tiles;
    private final WallDefinition[][] wallDefinitions;
    private final FloorCeilingDefinition floorCeilingDefinition;
    private final Vector2 playerStart;
    private final Array<EnemySpawn> enemySpawns;
    private final Array<PickupSpawn> pickupSpawns;
    private final Array<Vector2> exits;

    public Level(int width, int height, Tile[][] tiles, WallDefinition[][] wallDefinitions,
                 FloorCeilingDefinition floorCeilingDefinition, Vector2 playerStart,
                 Array<EnemySpawn> enemySpawns, Array<PickupSpawn> pickupSpawns, Array<Vector2> exits) {
        this.width = width;
        this.height = height;
        this.tiles = tiles;
        this.wallDefinitions = wallDefinitions;
        this.floorCeilingDefinition = floorCeilingDefinition;
        this.playerStart = playerStart;
        this.enemySpawns = enemySpawns;
        this.pickupSpawns = pickupSpawns;
        this.exits = exits;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Vector2 getPlayerStart() {
        return playerStart;
    }

    public Array<EnemySpawn> getEnemySpawns() {
        return enemySpawns;
    }

    public Array<PickupSpawn> getPickupSpawns() {
        return pickupSpawns;
    }

    public Array<Vector2> getExits() {
        return exits;
    }

    public Tile getTile(int x, int y) {
        if (!contains(x, y)) {
            return Tile.WALL;
        }
        return tiles[y][x];
    }

    public WallDefinition getWallDefinition(int x, int y) {
        if (!contains(x, y) || wallDefinitions[y][x] == null) {
            return WallDefinitions.defaultWall();
        }
        return wallDefinitions[y][x];
    }

    public FloorCeilingDefinition getFloorCeilingDefinition() {
        return floorCeilingDefinition;
    }

    public boolean isBlocking(int x, int y) {
        return getTile(x, y).isBlocking();
    }

    public boolean contains(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }
}
