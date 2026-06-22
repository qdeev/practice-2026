package ru.alexberd.retrodungeon.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import ru.alexberd.retrodungeon.world.CollisionSystem;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public class DesktopInputController implements InputController {
    @Override
    public void update(Player player, Level level, CollisionSystem collisionSystem, float delta) {
        float rotation = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.Q)) {
            rotation -= player.getRotationSpeed() * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.E)) {
            rotation += player.getRotationSpeed() * delta;
        }
        player.rotate(rotation);

        float forward = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            forward += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            forward -= 1f;
        }

        float strafe = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            strafe -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            strafe += 1f;
        }

        if (forward == 0f && strafe == 0f) {
            return;
        }

        float sin = (float) Math.sin(player.getAngle());
        float cos = (float) Math.cos(player.getAngle());
        float speed = player.getMoveSpeed() * delta;
        float dx = (cos * forward - sin * strafe) * speed;
        float dy = (sin * forward + cos * strafe) * speed;

        collisionSystem.move(player, level, dx, dy);
    }
}
