package ru.alexberd.retrodungeon.entity;

import ru.alexberd.retrodungeon.render.RaycastHit;

public class ShotResult {
    private final boolean fired;
    private final boolean reloadStarted;
    private final boolean dryFire;
    private final int damage;
    private final RaycastHit wallHit;

    public ShotResult(boolean fired, boolean reloadStarted, RaycastHit wallHit) {
        this(fired, reloadStarted, false, 0, wallHit);
    }

    public ShotResult(boolean fired, boolean reloadStarted, boolean dryFire, RaycastHit wallHit) {
        this(fired, reloadStarted, dryFire, 0, wallHit);
    }

    public ShotResult(boolean fired, boolean reloadStarted, boolean dryFire, int damage, RaycastHit wallHit) {
        this.fired = fired;
        this.reloadStarted = reloadStarted;
        this.dryFire = dryFire;
        this.damage = damage;
        this.wallHit = wallHit;
    }

    public boolean isFired() {
        return fired;
    }

    public boolean isReloadStarted() {
        return reloadStarted;
    }

    public boolean isDryFire() {
        return dryFire;
    }

    public int getDamage() {
        return damage;
    }

    public RaycastHit getWallHit() {
        return wallHit;
    }
}
