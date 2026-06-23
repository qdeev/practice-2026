package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.utils.Array;
import java.util.ArrayDeque;
import ru.alexberd.retrodungeon.game.AudioManager;
import ru.alexberd.retrodungeon.render.RaycastHit;
import ru.alexberd.retrodungeon.render.Raycaster;
import ru.alexberd.retrodungeon.world.CollisionSystem;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

/**
 * Обновляет врагов и применяет к ним попадания игрока.
 *
 * <p>Система отвечает за обнаружение игрока, движение, ближние атаки,
 * дальние атаки снарядами, смерть, звуки и выбор цели при выстреле.</p>
 */
public class EnemySystem {
    private static final float SHOT_HALF_ANGLE = (float) Math.toRadians(4f);
    private static final float PLAYER_VIEW_HALF_FOV = (float) Math.toRadians(34f);
    private static final float PROJECTILE_SPAWN_PADDING = 0.12f;
    private static final float RANGED_DISTANCE_TOLERANCE = 0.75f;

    private final Raycaster raycaster;
    private final ProjectileSystem projectileSystem;
    private final AudioManager audioManager;

    public EnemySystem(AudioManager audioManager) {
        this.audioManager = audioManager;
        raycaster = new Raycaster();
        projectileSystem = new ProjectileSystem();
    }

    public Array<Enemy> createEnemies(Level level) {
        Array<Enemy> enemies = new Array<>();
        for (EnemySpawn spawn : level.getEnemySpawns()) {
            preloadSounds(spawn.getDefinition().getViewDefinition());
            enemies.add(new Enemy(spawn.getDefinition(), spawn.getX(), spawn.getY()));
        }
        return enemies;
    }

    private void preloadSounds(EnemyViewDefinition viewDefinition) {
        if (viewDefinition == null) {
            return;
        }
        audioManager.preloadSound(viewDefinition.getActiveSoundPath());
        audioManager.preloadSound(viewDefinition.getAttackSoundPath());
        audioManager.preloadSound(viewDefinition.getDeathSoundPath());
    }

    public void update(Array<Enemy> enemies, Array<Projectile> projectiles, Player player, Level level,
                       CollisionSystem collisionSystem, float delta) {
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }

            enemy.updateAnimation(delta);
            updateAttackAnimation(enemy, player, level);
            if (!enemy.isAlive()) {
                updateDeath(enemy);
                continue;
            }

            enemy.setMoving(false);
            enemy.setAttackCooldown(enemy.getAttackCooldown() - delta);
            float dx = player.getX() - enemy.getX();
            float dy = player.getY() - enemy.getY();
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            boolean hasLineOfSight = hasLineOfSight(enemy, player, level, distance);
            if (hasLineOfSight) {
                enemy.rememberPlayerTile(toTile(player.getX()), toTile(player.getY()));
            }

            EnemyDefinition definition = enemy.getDefinition();
            if (!enemy.isAlerted()
                    && distance <= definition.getDetectionDistance()
                    && hasLineOfSight) {
                enemy.setAlerted(true);
            }

            if (!enemy.isAlerted()) {
                continue;
            }

            playActiveSoundIfVisible(enemy, player, level, distance);
            if (enemy.isAttackAnimating() && enemy.hasPendingMeleeAttack()) {
                continue;
            }

            if (definition.getAttackType() == AttackType.PROJECTILE) {
                updateProjectileEnemy(enemy, projectiles, player, level, distance, hasLineOfSight, delta);
            } else if (canAttack(enemy, player, level, distance)) {
                attack(enemy, projectiles, player);
            } else {
                // Если игрок виден, враг двигается напрямую. Если видимость потеряна,
                // он идёт к последней известной клетке, чтобы не застревать на углах.
                moveTowardPlayer(enemy, player, level, hasLineOfSight, distance, delta);
            }
        }
    }

    public void applyShot(Array<Enemy> enemies, Player player, ShotResult shotResult) {
        if (!shotResult.isFired() || shotResult.getWallHit() == null) {
            return;
        }

        Enemy target = null;
        float targetDistance = shotResult.getWallHit().getDistance();
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !enemy.isActive()) {
                continue;
            }

            float dx = enemy.getX() - player.getX();
            float dy = enemy.getY() - player.getY();
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance >= targetDistance) {
                continue;
            }

            float angleToEnemy = (float) Math.atan2(dy, dx);
            float angleDelta = Math.abs(normalizeAngle(angleToEnemy - player.getAngle()));
            if (angleDelta <= SHOT_HALF_ANGLE) {
                target = enemy;
                targetDistance = distance;
            }
        }

        if (target != null) {
            target.damage(shotResult.getDamage());
            target.setAlerted(true);
            if (!target.isAlive()) {
                playSound(target.getDefinition().getViewDefinition() == null
                    ? null
                    : target.getDefinition().getViewDefinition().getDeathSoundPath());
            }
        }
    }

    private boolean canAttack(Enemy enemy, Player player, Level level, float distance) {
        EnemyDefinition definition = enemy.getDefinition();
        if (definition.getAttackType() == AttackType.PROJECTILE) {
            return definition.getProjectileDefinition() != null
                && distance <= definition.getProjectileAttackDistance()
                && hasLineOfSight(enemy, player, level, distance);
        }
        return distance <= definition.getAttackDistance() && hasLineOfSight(enemy, player, level, distance);
    }

    private void attack(Enemy enemy, Array<Projectile> projectiles, Player player) {
        if (enemy.getAttackCooldown() > 0f) {
            return;
        }

        EnemyDefinition definition = enemy.getDefinition();
        enemy.playAttackAnimation();
        if (definition.getAttackType() == AttackType.PROJECTILE) {
            float dx = player.getX() - enemy.getX();
            float dy = player.getY() - enemy.getY();
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            float directionX = distance <= 0.001f ? 1f : dx / distance;
            float directionY = distance <= 0.001f ? 0f : dy / distance;
            float spawnOffset = definition.getCollisionRadius()
                + definition.getProjectileDefinition().getCollisionRadius()
                + PROJECTILE_SPAWN_PADDING;
            projectiles.add(projectileSystem.create(definition.getProjectileDefinition(),
                enemy.getX() + directionX * spawnOffset,
                enemy.getY() + directionY * spawnOffset,
                player.getX(), player.getY()));
            playSound(definition.getViewDefinition() == null
                ? null
                : definition.getViewDefinition().getAttackSoundPath());
        } else {
            EnemyViewDefinition viewDefinition = definition.getViewDefinition();
            if (viewDefinition != null && viewDefinition.getAttackFramePaths().length > 0) {
                enemy.queueMeleeAttack();
            } else {
                player.damage(definition.getAttackDamage(), enemy.getX(), enemy.getY());
                playSound(viewDefinition == null ? null : viewDefinition.getAttackSoundPath());
            }
        }
        enemy.setAttackCooldown(definition.getAttackCooldown());
    }

    private void updateProjectileEnemy(Enemy enemy, Array<Projectile> projectiles, Player player, Level level,
                                       float distance, boolean hasLineOfSight, float delta) {
        EnemyDefinition definition = enemy.getDefinition();

        if (hasLineOfSight && distance <= definition.getProjectileAttackDistance()) {
            if (distance < definition.getPreferredAttackDistance() - RANGED_DISTANCE_TOLERANCE) {
                moveAwayFromPlayer(enemy, player, level, distance, delta);
            } else if (distance > definition.getPreferredAttackDistance() + RANGED_DISTANCE_TOLERANCE) {
                moveTowardPlayer(enemy, player, level, true, distance, delta);
            }
            attack(enemy, projectiles, player);
            return;
        }

        moveTowardPlayer(enemy, player, level, hasLineOfSight, distance, delta);
    }

    private void moveTowardPlayer(Enemy enemy, Player player, Level level, boolean hasLineOfSight, float distance,
                                  float delta) {
        if (distance <= 0.001f) {
            return;
        }

        float targetX;
        float targetY;
        if (hasLineOfSight) {
            float directionX = (player.getX() - enemy.getX()) / distance;
            float directionY = (player.getY() - enemy.getY()) / distance;
            if (move(enemy, level, directionX, directionY, delta)) {
                return;
            }

            GridStep step = findNextStep(level, toTile(enemy.getX()), toTile(enemy.getY()),
                toTile(player.getX()), toTile(player.getY()));
            if (step == null) {
                return;
            }
            targetX = step.x + 0.5f;
            targetY = step.y + 0.5f;
        } else if (enemy.hasLastKnownPlayerPosition()) {
            GridStep step = findNextStep(level, toTile(enemy.getX()), toTile(enemy.getY()),
                enemy.getLastKnownPlayerTileX(), enemy.getLastKnownPlayerTileY());
            targetX = step == null ? enemy.getLastKnownPlayerTileX() + 0.5f : step.x + 0.5f;
            targetY = step == null ? enemy.getLastKnownPlayerTileY() + 0.5f : step.y + 0.5f;
        } else {
            return;
        }

        float dx = targetX - enemy.getX();
        float dy = targetY - enemy.getY();
        float targetDistance = (float) Math.sqrt(dx * dx + dy * dy);
        if (targetDistance <= 0.001f) {
            if (!hasLineOfSight) {
                enemy.clearLastKnownPlayerPosition();
            }
            return;
        }

        if (!hasLineOfSight && targetDistance <= 0.12f
                && toTile(enemy.getX()) == enemy.getLastKnownPlayerTileX()
                && toTile(enemy.getY()) == enemy.getLastKnownPlayerTileY()) {
            enemy.clearLastKnownPlayerPosition();
            return;
        }

        float directionX = dx / targetDistance;
        float directionY = dy / targetDistance;
        move(enemy, level, directionX, directionY, delta);
    }

    private void moveAwayFromPlayer(Enemy enemy, Player player, Level level, float distance, float delta) {
        if (distance <= 0.001f) {
            return;
        }

        float directionX = (enemy.getX() - player.getX()) / distance;
        float directionY = (enemy.getY() - player.getY()) / distance;
        move(enemy, level, directionX, directionY, delta);
    }

    private boolean move(Enemy enemy, Level level, float directionX, float directionY, float delta) {
        float step = enemy.getDefinition().getMoveSpeed() * delta;
        float startX = enemy.getX();
        float startY = enemy.getY();
        float targetX = enemy.getX() + directionX * step;
        float targetY = enemy.getY() + directionY * step;

        if (!isBlocked(level, targetX, enemy.getY(), enemy.getDefinition().getCollisionRadius())) {
            enemy.setPosition(targetX, enemy.getY());
        }
        if (!isBlocked(level, enemy.getX(), targetY, enemy.getDefinition().getCollisionRadius())) {
            enemy.setPosition(enemy.getX(), targetY);
        }
        boolean moved = Math.abs(enemy.getX() - startX) > 0.0001f || Math.abs(enemy.getY() - startY) > 0.0001f;
        enemy.setMoving(moved);
        return moved;
    }

    private boolean hasLineOfSight(Enemy enemy, Player player, Level level, float enemyDistance) {
        float angleToEnemy = (float) Math.atan2(enemy.getY() - player.getY(), enemy.getX() - player.getX());
        RaycastHit wallHit = raycaster.castAngle(level, player, angleToEnemy);
        return wallHit.getDistance() + 0.05f >= enemyDistance;
    }

    private boolean isBlocked(Level level, float x, float y, float radius) {
        return level.isBlocking(toTile(x - radius), toTile(y - radius))
            || level.isBlocking(toTile(x + radius), toTile(y - radius))
            || level.isBlocking(toTile(x - radius), toTile(y + radius))
            || level.isBlocking(toTile(x + radius), toTile(y + radius));
    }

    private int toTile(float position) {
        return (int) Math.floor(position);
    }

    private GridStep findNextStep(Level level, int startX, int startY, int targetX, int targetY) {
        if (!level.contains(startX, startY) || !level.contains(targetX, targetY)
                || level.isBlocking(targetX, targetY)) {
            return null;
        }

        if (startX == targetX && startY == targetY) {
            return null;
        }

        int width = level.getWidth();
        int height = level.getHeight();
        boolean[][] visited = new boolean[height][width];
        GridStep[][] previous = new GridStep[height][width];
        ArrayDeque<GridStep> queue = new ArrayDeque<>();

        visited[startY][startX] = true;
        queue.add(new GridStep(startX, startY));

        int[] offsetsX = {1, -1, 0, 0};
        int[] offsetsY = {0, 0, 1, -1};
        while (!queue.isEmpty()) {
            GridStep current = queue.removeFirst();
            if (current.x == targetX && current.y == targetY) {
                break;
            }

            for (int i = 0; i < offsetsX.length; i++) {
                int nextX = current.x + offsetsX[i];
                int nextY = current.y + offsetsY[i];
                if (!level.contains(nextX, nextY) || visited[nextY][nextX] || level.isBlocking(nextX, nextY)) {
                    continue;
                }

                visited[nextY][nextX] = true;
                previous[nextY][nextX] = current;
                queue.addLast(new GridStep(nextX, nextY));
            }
        }

        if (!visited[targetY][targetX]) {
            return null;
        }

        GridStep current = new GridStep(targetX, targetY);
        GridStep parent = previous[current.y][current.x];
        while (parent != null && !(parent.x == startX && parent.y == startY)) {
            current = parent;
            parent = previous[current.y][current.x];
        }
        return current;
    }

    private float normalizeAngle(float angle) {
        while (angle > Math.PI) {
            angle -= (float) Math.PI * 2f;
        }
        while (angle < -Math.PI) {
            angle += (float) Math.PI * 2f;
        }
        return angle;
    }

    private void playSound(String path) {
        if (path == null || path.isEmpty()) {
            return;
        }

        audioManager.playSound(path, 0.7f);
    }

    private void playActiveSoundIfVisible(Enemy enemy, Player player, Level level, float distance) {
        if (enemy.hasActiveSoundPlayed() || !isVisibleToPlayer(enemy, player, level, distance)) {
            return;
        }

        playSound(enemy.getDefinition().getViewDefinition() == null
            ? null
            : enemy.getDefinition().getViewDefinition().getActiveSoundPath());
        enemy.setActiveSoundPlayed(true);
    }

    private boolean isVisibleToPlayer(Enemy enemy, Player player, Level level, float distance) {
        float dx = enemy.getX() - player.getX();
        float dy = enemy.getY() - player.getY();
        float angleToEnemy = (float) Math.atan2(dy, dx);
        float angleDelta = Math.abs(normalizeAngle(angleToEnemy - player.getAngle()));
        return angleDelta <= PLAYER_VIEW_HALF_FOV && hasLineOfSight(enemy, player, level, distance);
    }

    private void updateDeath(Enemy enemy) {
        EnemyViewDefinition viewDefinition = enemy.getDefinition().getViewDefinition();
        if (viewDefinition == null || viewDefinition.getDeathFramePaths().length == 0) {
            enemy.finishDeath();
            return;
        }

        float duration = viewDefinition.getDeathFramePaths().length * viewDefinition.getFrameDuration();
        if (enemy.getDeathAnimationTime() >= duration) {
            enemy.finishDeath();
        }
    }

    private void updateAttackAnimation(Enemy enemy, Player player, Level level) {
        if (!enemy.isAttackAnimating()) {
            return;
        }

        EnemyViewDefinition viewDefinition = enemy.getDefinition().getViewDefinition();
        if (viewDefinition == null || viewDefinition.getAttackFramePaths().length == 0) {
            enemy.clearPendingMeleeAttack();
            enemy.finishAttackAnimation();
            return;
        }

        float duration = viewDefinition.getAttackFramePaths().length * viewDefinition.getFrameDuration();
        if (enemy.getAttackAnimationTime() >= duration) {
            if (enemy.hasPendingMeleeAttack() && enemy.isAlive()) {
                float dx = player.getX() - enemy.getX();
                float dy = player.getY() - enemy.getY();
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                if (distance <= enemy.getDefinition().getAttackDistance()
                        && hasLineOfSight(enemy, player, level, distance)) {
                    player.damage(enemy.getDefinition().getAttackDamage(), enemy.getX(), enemy.getY());
                }
                playSound(viewDefinition.getAttackSoundPath());
                enemy.clearPendingMeleeAttack();
            }
            enemy.finishAttackAnimation();
        }
    }

    public void dispose() {
        // Sounds are owned and disposed by AudioManager.
    }

    private static class GridStep {
        private final int x;
        private final int y;

        private GridStep(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
