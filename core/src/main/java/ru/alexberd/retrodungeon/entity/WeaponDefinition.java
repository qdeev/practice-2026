package ru.alexberd.retrodungeon.entity;

import ru.alexberd.retrodungeon.render.WeaponViewDefinition;

public class WeaponDefinition {
    private final String name;
    private final int damage;
    private final int ammoPerShot;
    private final int barrelCapacity;
    private final int startingReserveAmmo;
    private final int maxReserveAmmo;
    private final float shotCooldown;
    private final float reloadCooldown;
    private final WeaponViewDefinition viewDefinition;

    public WeaponDefinition(String name, int damage, int ammoPerShot, int barrelCapacity, int startingReserveAmmo,
                            int maxReserveAmmo, float shotCooldown, float reloadCooldown,
                            WeaponViewDefinition viewDefinition) {
        this.name = name;
        this.damage = damage;
        this.ammoPerShot = ammoPerShot;
        this.barrelCapacity = barrelCapacity;
        this.startingReserveAmmo = startingReserveAmmo;
        this.maxReserveAmmo = maxReserveAmmo;
        this.shotCooldown = shotCooldown;
        this.reloadCooldown = reloadCooldown;
        this.viewDefinition = viewDefinition;
    }

    public static WeaponDefinition coachgun() {
        return new WeaponDefinition("Coachgun", 35, 1, 2, 28, 80, 0.32f, 1.3f,
            WeaponViewDefinition.coachgun());
    }

    public static WeaponDefinition magnum() {
        return new WeaponDefinition("Magnum", 28, 1, 6, 24, 80, 0.42f, 1.85f,
            WeaponViewDefinition.magnum());
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getAmmoPerShot() {
        return ammoPerShot;
    }

    public int getBarrelCapacity() {
        return barrelCapacity;
    }

    public int getStartingReserveAmmo() {
        return startingReserveAmmo;
    }

    public int getMaxReserveAmmo() {
        return maxReserveAmmo;
    }

    public float getShotCooldown() {
        return shotCooldown;
    }

    public float getReloadCooldown() {
        return reloadCooldown;
    }

    public WeaponViewDefinition getViewDefinition() {
        return viewDefinition;
    }
}
