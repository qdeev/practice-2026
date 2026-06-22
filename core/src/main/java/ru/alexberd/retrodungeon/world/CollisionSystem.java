package ru.alexberd.retrodungeon.world;

public class CollisionSystem {
    private static final float PLAYER_RADIUS = 0.18f;

    public void move(Player player, Level level, float dx, float dy) {
        float targetX = player.getX() + dx;
        float targetY = player.getY() + dy;

        if (!isBlocked(level, targetX, player.getY())) {
            player.setPosition(targetX, player.getY());
        }

        if (!isBlocked(level, player.getX(), targetY)) {
            player.setPosition(player.getX(), targetY);
        }
    }

    private boolean isBlocked(Level level, float x, float y) {
        return level.isBlocking(toTile(x - PLAYER_RADIUS), toTile(y - PLAYER_RADIUS))
            || level.isBlocking(toTile(x + PLAYER_RADIUS), toTile(y - PLAYER_RADIUS))
            || level.isBlocking(toTile(x - PLAYER_RADIUS), toTile(y + PLAYER_RADIUS))
            || level.isBlocking(toTile(x + PLAYER_RADIUS), toTile(y + PLAYER_RADIUS));
    }

    private int toTile(float position) {
        return (int) Math.floor(position);
    }
}
