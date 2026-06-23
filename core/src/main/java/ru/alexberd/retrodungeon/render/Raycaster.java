package ru.alexberd.retrodungeon.render;

import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;
import ru.alexberd.retrodungeon.world.Tile;
import ru.alexberd.retrodungeon.world.WallDefinition;
import ru.alexberd.retrodungeon.world.WallDefinitions;

/**
 * Выпускает лучи по сеточной карте и находит ближайшую блокирующую стену.
 *
 * <p>Используется DDA-алгоритм: луч переходит от клетки к клетке, пока не встретит
 * стену или не достигнет максимальной дистанции.</p>
 */
public class Raycaster {
    private static final float FOV = (float) Math.toRadians(60f);
    private static final float MAX_DISTANCE = 32f;
    private static final float MIN_RAY_DIRECTION = 0.0001f;

    public float getFov() {
        return FOV;
    }

    public float getMaxDistance() {
        return MAX_DISTANCE;
    }

    public RaycastHit cast(Level level, Player player, float cameraX) {
        float rayAngle = player.getAngle() + cameraX * FOV * 0.5f;
        return castAngle(level, player, rayAngle);
    }

    public RaycastHit castAngle(Level level, Player player, float rayAngle) {
        float rayDirX = sanitize((float) Math.cos(rayAngle));
        float rayDirY = sanitize((float) Math.sin(rayAngle));

        int mapX = (int) Math.floor(player.getX());
        int mapY = (int) Math.floor(player.getY());

        float deltaDistX = Math.abs(1f / rayDirX);
        float deltaDistY = Math.abs(1f / rayDirY);

        int stepX;
        int stepY;
        float sideDistX;
        float sideDistY;

        if (rayDirX < 0f) {
            stepX = -1;
            sideDistX = (player.getX() - mapX) * deltaDistX;
        } else {
            stepX = 1;
            sideDistX = (mapX + 1f - player.getX()) * deltaDistX;
        }

        if (rayDirY < 0f) {
            stepY = -1;
            sideDistY = (player.getY() - mapY) * deltaDistY;
        } else {
            stepY = 1;
            sideDistY = (mapY + 1f - player.getY()) * deltaDistY;
        }

        boolean verticalSide = false;
        float distance = MAX_DISTANCE;

        for (int i = 0; i < MAX_DISTANCE * 2f; i++) {
            // DDA выбирает ближайшую следующую вертикальную или горизонтальную
            // границу клетки, поэтому не требуется идти по лучу мелкими шагами.
            if (sideDistX < sideDistY) {
                sideDistX += deltaDistX;
                mapX += stepX;
                verticalSide = true;
            } else {
                sideDistY += deltaDistY;
                mapY += stepY;
                verticalSide = false;
            }

            Tile tile = level.getTile(mapX, mapY);
            if (tile.isBlocking()) {
                if (verticalSide) {
                    distance = (mapX - player.getX() + (1f - stepX) * 0.5f) / rayDirX;
                } else {
                    distance = (mapY - player.getY() + (1f - stepY) * 0.5f) / rayDirY;
                }
                distance = Math.max(0.001f, Math.min(distance, MAX_DISTANCE));
                float wallX = verticalSide
                    ? player.getY() + distance * rayDirY
                    : player.getX() + distance * rayDirX;
                wallX -= (float) Math.floor(wallX);
                WallDefinition wallDefinition = level.getWallDefinition(mapX, mapY);
                return new RaycastHit(distance, mapX, mapY, verticalSide, tile, wallDefinition, wallX);
            }
        }

        return new RaycastHit(MAX_DISTANCE, mapX, mapY, verticalSide, Tile.WALL, WallDefinitions.defaultWall(), 0f);
    }

    private float sanitize(float value) {
        if (Math.abs(value) < MIN_RAY_DIRECTION) {
            return value < 0f ? -MIN_RAY_DIRECTION : MIN_RAY_DIRECTION;
        }
        return value;
    }
}
