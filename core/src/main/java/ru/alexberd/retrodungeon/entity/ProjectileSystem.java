package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.utils.Array;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class ProjectileSystem {
    private static final float PLAYER_HIT_RADIUS = 0.28f;
    private static final float IMPACT_FRAME_DURATION = 0.08f;

    public void update(Array<Projectile> projectiles, Player player, Level level, float delta) {
        for (int i = projectiles.size - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            projectile.update(delta);

            if (!projectile.isActive() || projectile.isImpactFinished(IMPACT_FRAME_DURATION)) {
                projectiles.removeIndex(i);
                continue;
            }

            if (projectile.isExploding()) {
                continue;
            }

            if (isBlocked(level, projectile)) {
                projectile.startImpact();
                continue;
            }

            if (hitsPlayer(projectile, player)) {
                player.damage(projectile.getDefinition().getDamage(), projectile.getX(), projectile.getY());
                projectile.startImpact();
            }
        }
    }

    public Projectile create(ProjectileDefinition definition, float x, float y, float targetX, float targetY) {
        float dx = targetX - x;
        float dy = targetY - y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance <= 0.001f) {
            return new Projectile(definition, x, y, 1f, 0f);
        }
        return new Projectile(definition, x, y, dx / distance, dy / distance);
    }

    private boolean isBlocked(Level level, Projectile projectile) {
        float radius = projectile.getDefinition().getCollisionRadius();
        return level.isBlocking(toTile(projectile.getX() - radius), toTile(projectile.getY() - radius))
            || level.isBlocking(toTile(projectile.getX() + radius), toTile(projectile.getY() - radius))
            || level.isBlocking(toTile(projectile.getX() - radius), toTile(projectile.getY() + radius))
            || level.isBlocking(toTile(projectile.getX() + radius), toTile(projectile.getY() + radius));
    }

    private boolean hitsPlayer(Projectile projectile, Player player) {
        float hitRadius = projectile.getDefinition().getCollisionRadius() + PLAYER_HIT_RADIUS;
        float dx = player.getX() - projectile.getX();
        float dy = player.getY() - projectile.getY();
        return dx * dx + dy * dy <= hitRadius * hitRadius;
    }

    private int toTile(float position) {
        return (int) Math.floor(position);
    }
}
