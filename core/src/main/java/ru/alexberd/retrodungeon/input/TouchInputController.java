package ru.alexberd.retrodungeon.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import ru.alexberd.retrodungeon.world.CollisionSystem;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class TouchInputController implements InputController {
    private static final int MAX_POINTERS = 5;
    private static final float STICK_RADIUS = 90f;
    private static final float LOOK_SENSITIVITY = 0.008f;

    private int movePointer = -1;
    private int lookPointer = -1;
    private float moveStartX;
    private float moveStartY;
    private float moveCurrentX;
    private float moveCurrentY;
    private float lookPreviousX;

    @Override
    public void update(Player player, Level level, CollisionSystem collisionSystem, float delta) {
        updatePointers();
        updateLook(player);
        updateMovement(player, level, collisionSystem, delta);
    }

    public boolean isMoveActive() {
        return movePointer != -1;
    }

    public float getMoveStartX() {
        return moveStartX;
    }

    public float getMoveStartY() {
        return toRenderY(moveStartY);
    }

    public float getMoveCurrentX() {
        return moveCurrentX;
    }

    public float getMoveCurrentY() {
        return toRenderY(moveCurrentY);
    }

    public float getStickRadius() {
        return STICK_RADIUS;
    }

    public void reset() {
        movePointer = -1;
        lookPointer = -1;
    }

    private void updatePointers() {
        if (movePointer != -1 && !Gdx.input.isTouched(movePointer)) {
            movePointer = -1;
        }
        if (lookPointer != -1 && !Gdx.input.isTouched(lookPointer)) {
            lookPointer = -1;
        }

        for (int pointer = 0; pointer < MAX_POINTERS; pointer++) {
            if (!Gdx.input.isTouched(pointer) || pointer == movePointer || pointer == lookPointer) {
                continue;
            }

            float x = Gdx.input.getX(pointer);
            if (x < Gdx.graphics.getWidth() * 0.5f && movePointer == -1) {
                movePointer = pointer;
                moveStartX = x;
                moveStartY = Gdx.input.getY(pointer);
                moveCurrentX = moveStartX;
                moveCurrentY = moveStartY;
            } else if (x >= Gdx.graphics.getWidth() * 0.5f && lookPointer == -1) {
                lookPointer = pointer;
                lookPreviousX = x;
            }
        }

        if (movePointer != -1) {
            moveCurrentX = Gdx.input.getX(movePointer);
            moveCurrentY = Gdx.input.getY(movePointer);
        }
    }

    private void updateLook(Player player) {
        if (lookPointer == -1) {
            return;
        }

        float currentX = Gdx.input.getX(lookPointer);
        float dx = currentX - lookPreviousX;
        player.rotate(dx * LOOK_SENSITIVITY);
        lookPreviousX = currentX;
    }

    private void updateMovement(Player player, Level level, CollisionSystem collisionSystem, float delta) {
        if (movePointer == -1) {
            return;
        }

        Vector2 stick = new Vector2(moveCurrentX - moveStartX, moveStartY - moveCurrentY);
        if (stick.len2() < 16f) {
            return;
        }
        stick.clamp(0f, STICK_RADIUS).scl(1f / STICK_RADIUS);

        float forward = stick.y;
        float strafe = stick.x;
        float sin = (float) Math.sin(player.getAngle());
        float cos = (float) Math.cos(player.getAngle());
        float speed = player.getMoveSpeed() * delta;
        float dx = (cos * forward - sin * strafe) * speed;
        float dy = (sin * forward + cos * strafe) * speed;

        collisionSystem.move(player, level, dx, dy);
    }

    private float toRenderY(float inputY) {
        return Gdx.graphics.getHeight() - inputY;
    }
}
