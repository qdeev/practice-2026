package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.alexberd.retrodungeon.game.AudioManager;
import ru.alexberd.retrodungeon.render.AnimatedWeaponView;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class WeaponSlot {
    private final Weapon weapon;
    private final AnimatedWeaponView view;

    public WeaponSlot(AudioManager audioManager, WeaponDefinition definition) {
        weapon = new Weapon(definition);
        view = new AnimatedWeaponView(audioManager, definition.getViewDefinition());
    }

    public void update(float delta) {
        weapon.update(delta);
        view.update(delta);
    }

    public ShotResult fire(Player player, Level level) {
        ShotResult shotResult = weapon.fire(player, level);
        if (shotResult.isDryFire()) {
            view.playDryFire();
            return shotResult;
        }
        if (!shotResult.isFired()) {
            return shotResult;
        }

        if (shotResult.isReloadStarted()) {
            view.playFireAndReload();
        } else {
            view.playFireOnly();
        }
        return shotResult;
    }

    public void render(SpriteBatch batch, int screenWidth, int screenHeight) {
        view.render(batch, screenWidth, screenHeight);
    }

    public void reset() {
        weapon.reset();
        view.reset();
    }

    public void resetView() {
        view.reset();
        view.playDrawSound();
    }

    public void stopView() {
        view.reset();
    }

    public void dispose() {
        view.dispose();
    }

    public Weapon getWeapon() {
        return weapon;
    }
}
