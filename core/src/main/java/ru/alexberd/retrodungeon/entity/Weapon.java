package ru.alexberd.retrodungeon.entity;

import ru.alexberd.retrodungeon.render.Raycaster;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class Weapon {
    private final WeaponDefinition definition;
    private final Raycaster raycaster;
    private float cooldownLeft;
    private float flashLeft;
    private int loadedShells;
    private int reserveAmmo;
    private boolean reloading;
    private ShotResult lastShot;

    public Weapon(WeaponDefinition definition) {
        this.definition = definition;
        raycaster = new Raycaster();
        reset();
    }

    public void reset() {
        cooldownLeft = 0f;
        flashLeft = 0f;
        loadedShells = definition.getBarrelCapacity();
        reserveAmmo = definition.getStartingReserveAmmo();
        reloading = false;
        lastShot = new ShotResult(false, false, null);
    }

    public void update(float delta) {
        cooldownLeft = Math.max(0f, cooldownLeft - delta);
        if (reloading && cooldownLeft <= 0f) {
            int loaded = Math.min(definition.getBarrelCapacity(), reserveAmmo);
            loadedShells = loaded;
            reserveAmmo -= loaded;
            reloading = false;
        }
        flashLeft = Math.max(0f, flashLeft - delta);
    }

    public ShotResult fire(Player player, Level level) {
        if (cooldownLeft > 0f) {
            lastShot = new ShotResult(false, false, null);
            return lastShot;
        }
        if (loadedShells < definition.getAmmoPerShot()) {
            lastShot = new ShotResult(false, false, true, null);
            return lastShot;
        }

        loadedShells -= definition.getAmmoPerShot();
        boolean reloadStarted = loadedShells == 0 && reserveAmmo > 0;
        reloading = reloadStarted;
        cooldownLeft = reloadStarted ? definition.getReloadCooldown() : definition.getShotCooldown();
        flashLeft = 0.1f;
        lastShot = new ShotResult(true, reloadStarted, false, definition.getDamage(), raycaster.cast(level, player, 0f));
        return lastShot;
    }

    public boolean isFlashing() {
        return flashLeft > 0f;
    }

    public ShotResult getLastShot() {
        return lastShot;
    }

    public int getLoadedShells() {
        return loadedShells;
    }

    public int getReserveAmmo() {
        return reserveAmmo;
    }

    public boolean addReserveAmmo(int amount) {
        if (reserveAmmo >= definition.getMaxReserveAmmo()) {
            return false;
        }
        reserveAmmo = Math.min(definition.getMaxReserveAmmo(), reserveAmmo + amount);
        return true;
    }

    public String getName() {
        return definition.getName();
    }
}
