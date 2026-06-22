package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class PickupSystem {
    public Array<Pickup> createPickups(Level level) {
        Array<Pickup> pickups = new Array<>();
        for (PickupSpawn spawn : level.getPickupSpawns()) {
            pickups.add(new Pickup(spawn.getDefinition(), spawn.getX(), spawn.getY()));
        }
        return pickups;
    }

    public void update(Array<Pickup> pickups, Player player, WeaponInventory weaponInventory) {
        for (Pickup pickup : pickups) {
            if (!pickup.isActive()) {
                continue;
            }

            float dx = pickup.getX() - player.getX();
            float dy = pickup.getY() - player.getY();
            float pickupDistanceSquared = pickup.getDefinition().getPickupRadius()
                * pickup.getDefinition().getPickupRadius();
            if (dx * dx + dy * dy <= pickupDistanceSquared && applyPickup(pickup, player, weaponInventory)) {
                pickup.collect();
                player.registerPickup();
            }
        }
    }

    public void spawnDrops(Array<Pickup> pickups, Array<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive() || enemy.hasDropRolled()) {
                continue;
            }

            enemy.setDropRolled(true);
            DropDefinition[] dropTable = enemy.getDefinition().getDropTable();
            for (DropDefinition dropDefinition : dropTable) {
                if (MathUtils.random() <= dropDefinition.getChance()) {
                    pickups.add(new Pickup(dropDefinition.getPickupDefinition(), enemy.getX(), enemy.getY()));
                    break;
                }
            }
        }
    }

    private boolean applyPickup(Pickup pickup, Player player, WeaponInventory weaponInventory) {
        PickupDefinition definition = pickup.getDefinition();
        switch (definition.getType()) {
            case HEALTH:
                return player.heal(definition.getAmount());
            case AMMO:
                return weaponInventory.addAmmoToActive(definition.getAmount());
            case ARMOR:
                return player.addArmor(definition.getAmount());
            case WEAPON:
                if (definition.getWeaponDefinition() == null) {
                    return false;
                }
                weaponInventory.addWeapon(definition.getWeaponDefinition());
                return true;
            default:
                return false;
        }
    }
}
