package ru.alexberd.retrodungeon.input;

import ru.alexberd.retrodungeon.world.CollisionSystem;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

public interface InputController {
    void update(Player player, Level level, CollisionSystem collisionSystem, float delta);
}
