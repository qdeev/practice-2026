package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import ru.alexberd.retrodungeon.entity.WeaponSlot;
import ru.alexberd.retrodungeon.world.Player;

public class DoomFaceController {
    private static final float MIN_IDLE_DURATION = 1.8f;
    private static final float MAX_IDLE_DURATION = 3.8f;
    private static final float DAMAGE_REACTION_DURATION = 0.7f;
    private static final float PICKUP_REACTION_DURATION = 1.1f;
    private static final float FIRE_REACTION_DURATION = 1.25f;
    private static final int HEAVY_DAMAGE_THRESHOLD = 20;
    private static final float DIRECTION_THRESHOLD = (float) Math.toRadians(18f);

    private final DoomHudAssets assets;
    private Player trackedPlayer;
    private DoomFaceExpression expression = DoomFaceExpression.IDLE_0;
    private float idleTimeLeft;
    private float reactionTimeLeft;
    private int lastDamageEventId;
    private int lastPickupEventId;

    public DoomFaceController(DoomHudAssets assets) {
        this.assets = assets;
        resetIdleTimer();
    }

    public void update(float delta, Player player, WeaponSlot activeWeapon) {
        ensurePlayer(player);
        if (player.getHealth() <= 0) {
            return;
        }

        float previousReactionTime = reactionTimeLeft;
        reactionTimeLeft = Math.max(0f, reactionTimeLeft - delta);
        if (previousReactionTime > 0f && reactionTimeLeft <= 0f) {
            expression = DoomFaceExpression.IDLE_0;
            resetIdleTimer();
        }
        if (player.getDamageEventId() != lastDamageEventId) {
            lastDamageEventId = player.getDamageEventId();
            expression = damageExpression(player);
            reactionTimeLeft = DAMAGE_REACTION_DURATION;
            return;
        }

        if (player.getPickupEventId() != lastPickupEventId) {
            lastPickupEventId = player.getPickupEventId();
            expression = DoomFaceExpression.EVIL_GRIN;
            reactionTimeLeft = PICKUP_REACTION_DURATION;
            return;
        }

        if (activeWeapon.getWeapon().isFlashing() && reactionTimeLeft <= 0f) {
            expression = DoomFaceExpression.RAMPAGE;
            reactionTimeLeft = FIRE_REACTION_DURATION;
            return;
        }

        if (reactionTimeLeft > 0f) {
            return;
        }

        idleTimeLeft -= delta;
        if (idleTimeLeft <= 0f) {
            int nextIdle = MathUtils.random(2);
            expression = DoomFaceExpression.values()[DoomFaceExpression.IDLE_0.ordinal() + nextIdle];
            resetIdleTimer();
        }
    }

    public TextureRegion currentFrame(Player player) {
        if (player.getHealth() <= 0) {
            return assets.deadFace();
        }
        return assets.faceFrame(painLevel(player.getHealth()), expression);
    }

    private DoomFaceExpression damageExpression(Player player) {
        if (player.getLastDamageAmount() >= HEAVY_DAMAGE_THRESHOLD || !player.hasDamageSource()) {
            return DoomFaceExpression.OUCH;
        }

        float sourceAngle = (float) Math.atan2(player.getLastDamageSourceY() - player.getY(),
            player.getLastDamageSourceX() - player.getX());
        float angleDelta = normalizeAngle(sourceAngle - player.getAngle());
        if (angleDelta > DIRECTION_THRESHOLD) {
            return DoomFaceExpression.TURN_RIGHT;
        }
        if (angleDelta < -DIRECTION_THRESHOLD) {
            return DoomFaceExpression.TURN_LEFT;
        }
        return DoomFaceExpression.OUCH;
    }

    private void ensurePlayer(Player player) {
        if (trackedPlayer == player) {
            return;
        }
        trackedPlayer = player;
        expression = DoomFaceExpression.IDLE_0;
        reactionTimeLeft = 0f;
        lastDamageEventId = player.getDamageEventId();
        lastPickupEventId = player.getPickupEventId();
        resetIdleTimer();
    }

    private int painLevel(int health) {
        if (health >= 80) {
            return 0;
        }
        if (health >= 60) {
            return 1;
        }
        if (health >= 40) {
            return 2;
        }
        if (health >= 20) {
            return 3;
        }
        return 4;
    }

    private void resetIdleTimer() {
        idleTimeLeft = MathUtils.random(MIN_IDLE_DURATION, MAX_IDLE_DURATION);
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
}
