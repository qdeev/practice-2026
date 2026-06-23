package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import ru.alexberd.retrodungeon.game.AudioManager;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

/**
 * Хранит оружие игрока и управляет активным слотом.
 *
 * <p>Каждый слот содержит игровую модель оружия и его анимированный вид. Это позволяет
 * переключать оружие без смешивания логики боезапаса и отрисовки.</p>
 */
public class WeaponInventory {
    private final Array<WeaponSlot> weapons = new Array<>();
    private final AudioManager audioManager;
    private int activeIndex;

    public WeaponInventory(AudioManager audioManager, WeaponDefinition startingWeapon) {
        this.audioManager = audioManager;
        addWeapon(startingWeapon);
    }

    public boolean addWeapon(WeaponDefinition definition) {
        if (definition == null) {
            return false;
        }
        if (hasWeapon(definition.getName())) {
            return false;
        }
        weapons.add(new WeaponSlot(audioManager, definition));
        return true;
    }

    public boolean canSwitch() {
        return weapons.size > 1;
    }

    public void nextWeapon() {
        if (!canSwitch()) {
            return;
        }
        getActiveWeapon().stopView();
        activeIndex = (activeIndex + 1) % weapons.size;
        getActiveWeapon().resetView();
    }

    public void update(float delta) {
        for (WeaponSlot weapon : weapons) {
            weapon.update(delta);
        }
    }

    public ShotResult fire(Player player, Level level) {
        return getActiveWeapon().fire(player, level);
    }

    public void render(SpriteBatch batch, int screenWidth, int screenHeight) {
        getActiveWeapon().render(batch, screenWidth, screenHeight);
    }

    public void reset() {
        activeIndex = 0;
        for (WeaponSlot weapon : weapons) {
            weapon.reset();
        }
    }

    public void dispose() {
        for (WeaponSlot weapon : weapons) {
            weapon.dispose();
        }
    }

    public WeaponSlot getActiveWeapon() {
        return weapons.get(activeIndex);
    }

    public int size() {
        return weapons.size;
    }

    public boolean addAmmoToActive(int amount) {
        return getActiveWeapon().getWeapon().addReserveAmmo(amount);
    }

    private boolean hasWeapon(String name) {
        for (WeaponSlot weapon : weapons) {
            if (weapon.getWeapon().getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
