package ru.alexberd.retrodungeon.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import ru.alexberd.retrodungeon.MyGdxGame;
import ru.alexberd.retrodungeon.entity.Enemy;
import ru.alexberd.retrodungeon.entity.EnemySystem;
import ru.alexberd.retrodungeon.entity.Pickup;
import ru.alexberd.retrodungeon.entity.PickupSystem;
import ru.alexberd.retrodungeon.entity.Projectile;
import ru.alexberd.retrodungeon.entity.ProjectileSystem;
import ru.alexberd.retrodungeon.entity.ShotResult;
import ru.alexberd.retrodungeon.entity.WeaponDefinition;
import ru.alexberd.retrodungeon.entity.WeaponInventory;
import ru.alexberd.retrodungeon.entity.WeaponSlot;
import ru.alexberd.retrodungeon.game.AudioManager;
import ru.alexberd.retrodungeon.game.GameState;
import ru.alexberd.retrodungeon.input.DesktopInputController;
import ru.alexberd.retrodungeon.input.InputController;
import ru.alexberd.retrodungeon.input.TouchInputController;
import ru.alexberd.retrodungeon.render.WorldRenderer;
import ru.alexberd.retrodungeon.ui.DoomHudAssets;
import ru.alexberd.retrodungeon.ui.GameHudRenderer;
import ru.alexberd.retrodungeon.ui.MenuBackgroundRenderer;
import ru.alexberd.retrodungeon.ui.MenuUiResources;
import ru.alexberd.retrodungeon.ui.TouchControlAssets;
import ru.alexberd.retrodungeon.world.CollisionSystem;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.LevelLoader;
import ru.alexberd.retrodungeon.world.Player;

/**
 * Основной игровой экран уровня.
 *
 * <p>Класс связывает ввод, состояние игрока, врагов, оружие, предметы, портал победы,
 * отрисовку мира и HUD. Игровая логика вынесена в отдельные системы, поэтому здесь
 * остаётся роль координатора кадра и переходов между состояниями.</p>
 */
public class GameScreen extends ScreenAdapter {
    private static final String LEVEL_PATH = "levels/level01.txt";
    private static final float FIRE_BUTTON_RADIUS = 90f;
    private static final float SWITCH_BUTTON_RADIUS = 70f;
    private static final float CONTROL_EDGE_MARGIN = 44f;
    private static final float CONTROL_GAP = 36f;
    private static final float DEATH_SCREEN_DELAY = 1.5f;
    private static final float PORTAL_OPEN_DELAY = 1.25f;
    private static final float PORTAL_ENTRY_RADIUS = 0.52f;
    private static final boolean PORTAL_TEST_MODE = false;
    private static final String INTRO_MESSAGE = "KILL THEM ALL";
    private static final float INTRO_LETTER_INTERVAL = 0.09f;
    private static final float INTRO_HOLD_TIME = 1.2f;
    private static final float INTRO_FADE_TIME = 0.45f;
    private static final String PLAYER_DEATH_SOUND_PATH = "sounds/player/death_scream.ogg";
    private static final String PORTAL_OPEN_SOUND_PATH = "sounds/exits/portal.mp3";

    private final MyGdxGame game;
    private final SpriteBatch batch;
    private final AudioManager audioManager;
    private final DoomHudAssets doomHudAssets;
    private final GameHudRenderer gameHudRenderer;
    private final BitmapFont font;
    private final GlyphLayout introLayout;
    private final ShapeRenderer hudRenderer;
    private final WorldRenderer worldRenderer;
    private final EnemySystem enemySystem;
    private final PickupSystem pickupSystem;
    private final ProjectileSystem projectileSystem;
    private final CollisionSystem collisionSystem;
    private final InputController desktopInputController;
    private final TouchInputController touchInputController;
    private final TouchControlAssets touchControlAssets;
    private final Stage pauseStage;
    private final MenuBackgroundRenderer pauseBackgroundRenderer;
    private final MenuUiResources pauseUiResources;
    private Level level;
    private Player player;
    private Array<Enemy> enemies;
    private Array<Pickup> pickups;
    private Array<Projectile> projectiles;
    private WeaponInventory weaponInventory;
    private String errorMessage;
    private GameState gameState;
    private boolean pauseButtonTouchDown;
    private boolean switchButtonTouchDown;
    private boolean debugVisible;
    private boolean suppressTouchUntilRelease;
    private float defeatTime;
    private boolean deathTransitionQueued;
    private float portalOpenTime;
    private boolean portalActive;
    private boolean victoryTransitionQueued;
    private float introMessageTime;

    public GameScreen(MyGdxGame game, AudioManager audioManager) {
        this.game = game;
        this.audioManager = audioManager;
        batch = new SpriteBatch();
        doomHudAssets = new DoomHudAssets();
        font = doomHudAssets.getFont();
        font.getData().setScale(2f);
        introLayout = new GlyphLayout();
        gameHudRenderer = new GameHudRenderer(doomHudAssets);
        hudRenderer = new ShapeRenderer();
        worldRenderer = new WorldRenderer();
        enemySystem = new EnemySystem(audioManager);
        pickupSystem = new PickupSystem();
        projectileSystem = new ProjectileSystem();
        collisionSystem = new CollisionSystem();
        desktopInputController = new DesktopInputController();
        touchInputController = new TouchInputController();
        touchControlAssets = new TouchControlAssets();
        pauseStage = new Stage(new ExtendViewport(960f, 540f));
        pauseBackgroundRenderer = new MenuBackgroundRenderer("textures/ui/pause_background.png");
        pauseUiResources = new MenuUiResources();
        buildPauseMenu();
        audioManager.preloadSound(PLAYER_DEATH_SOUND_PATH);
        audioManager.preloadSound(PORTAL_OPEN_SOUND_PATH);
        enemies = new Array<>();
        pickups = new Array<>();
        projectiles = new Array<>();
        restartLevel();
    }

    private void restartLevel() {
        if (weaponInventory != null) {
            weaponInventory.dispose();
        }
        weaponInventory = new WeaponInventory(audioManager, WeaponDefinition.coachgun());
        try {
            level = new LevelLoader().load(LEVEL_PATH);
            player = new Player(level.getPlayerStart().x, level.getPlayerStart().y, 0f);
            enemies = enemySystem.createEnemies(level);
            pickups = pickupSystem.createPickups(level);
            projectiles = new Array<>();
            errorMessage = null;
            gameState = GameState.PLAYING;
            defeatTime = 0f;
            deathTransitionQueued = false;
            portalOpenTime = 0f;
            portalActive = PORTAL_TEST_MODE;
            victoryTransitionQueued = false;
            introMessageTime = 0f;
        } catch (GdxRuntimeException exception) {
            level = null;
            player = null;
            enemies = new Array<>();
            pickups = new Array<>();
            projectiles = new Array<>();
            errorMessage = exception.getMessage();
            gameState = GameState.ERROR;
        }
    }

    @Override
    public void render(float delta) {
        handleGlobalInput();
        updateTouchSuppression();

        if (gameState == GameState.PLAYING) {
            desktopInputController.update(player, level, collisionSystem, delta);
            if (isMobile() && !suppressTouchUntilRelease) {
                touchInputController.update(player, level, collisionSystem, delta);
            }
            enemySystem.update(enemies, projectiles, player, level, collisionSystem, delta);
            projectileSystem.update(projectiles, player, level, delta);
            pickupSystem.spawnDrops(pickups, enemies);
            pickupSystem.update(pickups, player, weaponInventory);
            weaponInventory.update(delta);
            handleWeaponInput();
            gameHudRenderer.update(delta, player, weaponInventory.getActiveWeapon());
            introMessageTime += Math.min(delta, 0.1f);
            updatePortal(delta);
            updateGameState();
        } else if (gameState == GameState.DEFEAT) {
            updateDefeatTransition(delta);
        }

        ScreenUtils.clear(0.04f, 0.04f, 0.06f, 1f);

        if (gameState == GameState.ERROR) {
            renderError();
        } else {
            worldRenderer.render(level, player, enemies, projectiles, pickups, portalActive,
                Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            if (gameState != GameState.DEFEAT) {
                renderWeaponHud();
                renderWeaponSprite();
            }
            renderGameHud();
            if (gameState == GameState.PLAYING) {
                renderTouchControls();
                renderIntroMessage();
            }
            if (debugVisible) {
                renderDebugText();
            }
            renderStateOverlay(delta);
        }
    }

    private void handleGlobalInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.Z)) {
            restartLevel();
            audioManager.resumeMusic();
            Gdx.input.setInputProcessor(null);
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            debugVisible = !debugVisible;
        }

        boolean escapePressed = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
        if (escapePressed) {
            if (gameState == GameState.PLAYING) {
                setPaused(true);
            } else if (gameState == GameState.PAUSED) {
                setPaused(false);
            }
        } else if (gameState == GameState.PLAYING && isMobilePauseJustPressed()) {
            setPaused(true);
        }

        if (gameState == GameState.PLAYING && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            weaponInventory.nextWeapon();
        }
    }

    @Override
    public void show() {
        audioManager.playLevelMusic();
        if (gameState == GameState.PAUSED) {
            audioManager.pauseMusic();
            Gdx.input.setInputProcessor(pauseStage);
        } else {
            Gdx.input.setInputProcessor(null);
        }
    }

    private void buildPauseMenu() {
        Table root = new Table();
        root.setFillParent(true);
        root.center();
        pauseStage.addActor(root);

        Label title = new Label("PAUSED", pauseUiResources.getLabelStyle());
        title.setFontScale(pauseUiResources.getTitleFontScale());
        root.add(title).padBottom(42f).row();

        TextButton resume = new TextButton("Resume Game", pauseUiResources.getButtonStyle());
        resume.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setPaused(false);
            }
        });
        root.add(resume).width(330f).height(60f).padBottom(14f).row();

        TextButton options = new TextButton("Options", pauseUiResources.getButtonStyle());
        options.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(() -> game.showOptionsFromGame(GameScreen.this));
            }
        });
        root.add(options).width(330f).height(60f).padBottom(14f).row();

        TextButton mainMenu = new TextButton("Main Menu", pauseUiResources.getButtonStyle());
        mainMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.postRunnable(game::showMainMenu);
            }
        });
        root.add(mainMenu).width(330f).height(60f).row();
    }

    private void setPaused(boolean paused) {
        gameState = paused ? GameState.PAUSED : GameState.PLAYING;
        if (paused) {
            touchInputController.reset();
            pauseButtonTouchDown = false;
            switchButtonTouchDown = false;
            audioManager.pauseMusic();
            Gdx.input.setInputProcessor(pauseStage);
        } else {
            suppressTouchUntilRelease = isMobile() && isAnyPointerTouched();
            audioManager.resumeMusic();
            Gdx.input.setInputProcessor(null);
        }
    }

    private void updateTouchSuppression() {
        if (!suppressTouchUntilRelease || isAnyPointerTouched()) {
            return;
        }
        suppressTouchUntilRelease = false;
        pauseButtonTouchDown = false;
        switchButtonTouchDown = false;
        touchInputController.reset();
    }

    private boolean isAnyPointerTouched() {
        for (int pointer = 0; pointer < 5; pointer++) {
            if (Gdx.input.isTouched(pointer)) {
                return true;
            }
        }
        return false;
    }

    private void handleWeaponInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
            || isMobileFirePressed()) {
            ShotResult shotResult = weaponInventory.fire(player, level);
            if (shotResult.isFired()) {
                enemySystem.applyShot(enemies, player, shotResult);
            }
        }

        if (isMobileSwitchWeaponPressed()) {
            weaponInventory.nextWeapon();
        }
    }

    private boolean isMobileFirePressed() {
        if (!isMobile() || suppressTouchUntilRelease) {
            return false;
        }

        float buttonX = fireButtonX();
        float buttonY = fireButtonY();
        for (int pointer = 0; pointer < 5; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }

            float touchX = Gdx.input.getX(pointer);
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY(pointer);
            float dx = touchX - buttonX;
            float dy = touchY - buttonY;
            if (dx * dx + dy * dy <= FIRE_BUTTON_RADIUS * FIRE_BUTTON_RADIUS) {
                return true;
            }
        }
        return false;
    }

    private boolean isMobileSwitchWeaponPressed() {
        if (!isMobile() || suppressTouchUntilRelease) {
            switchButtonTouchDown = false;
            return false;
        }

        float buttonX = switchButtonX();
        float buttonY = fireButtonY();
        boolean touched = false;
        for (int pointer = 0; pointer < 5; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }

            float touchX = Gdx.input.getX(pointer);
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY(pointer);
            float dx = touchX - buttonX;
            float dy = touchY - buttonY;
            if (dx * dx + dy * dy <= SWITCH_BUTTON_RADIUS * SWITCH_BUTTON_RADIUS) {
                touched = true;
                break;
            }
        }

        boolean justPressed = touched && !switchButtonTouchDown;
        switchButtonTouchDown = touched;
        return justPressed;
    }

    private float fireButtonX() {
        return Gdx.graphics.getWidth() - FIRE_BUTTON_RADIUS - CONTROL_EDGE_MARGIN;
    }

    private float fireButtonY() {
        return FIRE_BUTTON_RADIUS + CONTROL_EDGE_MARGIN;
    }

    private float switchButtonX() {
        return fireButtonX() - FIRE_BUTTON_RADIUS - SWITCH_BUTTON_RADIUS - CONTROL_GAP;
    }

    private boolean isMobilePauseJustPressed() {
        if (!isMobile()) {
            pauseButtonTouchDown = false;
            return false;
        }

        boolean touched = false;
        Rectangle pauseBounds = gameHudRenderer.pauseButtonBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        for (int pointer = 0; pointer < 5; pointer++) {
            if (!Gdx.input.isTouched(pointer)) {
                continue;
            }
            float touchX = Gdx.input.getX(pointer);
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY(pointer);
            if (pauseBounds.contains(touchX, touchY)) {
                touched = true;
                break;
            }
        }

        boolean justPressed = touched && !pauseButtonTouchDown;
        pauseButtonTouchDown = touched;
        return justPressed;
    }

    private void updateGameState() {
        if (player.getHealth() <= 0) {
            gameState = GameState.DEFEAT;
            audioManager.pauseMusic();
            audioManager.playSound(PLAYER_DEATH_SOUND_PATH);
            return;
        }

        if (!portalActive || victoryTransitionQueued) {
            return;
        }

        float entryRadiusSquared = PORTAL_ENTRY_RADIUS * PORTAL_ENTRY_RADIUS;
        for (Vector2 exit : level.getExits()) {
            float dx = player.getX() - exit.x;
            float dy = player.getY() - exit.y;
            if (dx * dx + dy * dy <= entryRadiusSquared) {
                gameState = GameState.VICTORY;
                victoryTransitionQueued = true;
                Gdx.app.postRunnable(game::showVictoryScreen);
                return;
            }
        }
    }

    private void updatePortal(float delta) {
        if (portalActive || hasLivingEnemies()) {
            return;
        }

        // Портал появляется не мгновенно: короткая пауза даёт игроку понять,
        // что зачистка закончилась, а звук открытия становится заметнее.
        portalOpenTime += Math.min(delta, 0.1f);
        if (portalOpenTime >= PORTAL_OPEN_DELAY) {
            portalActive = true;
            audioManager.playSound(PORTAL_OPEN_SOUND_PATH);
        }
    }

    private boolean hasLivingEnemies() {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private void updateDefeatTransition(float delta) {
        defeatTime += Math.min(delta, 0.1f);
        if (defeatTime < DEATH_SCREEN_DELAY || deathTransitionQueued) {
            return;
        }

        deathTransitionQueued = true;
        Gdx.app.postRunnable(game::showDeathScreen);
    }

    private void renderError() {
        batch.begin();
        font.setColor(1f, 0.12f, 0.08f, 1f);
        font.draw(batch, "Level loading failed", 24f, Gdx.graphics.getHeight() - 24f);
        font.setColor(Color.WHITE);
        font.draw(batch, errorMessage == null ? "Unknown error" : errorMessage, 24f, Gdx.graphics.getHeight() - 48f);
        font.draw(batch, "Press Z to retry.", 24f, Gdx.graphics.getHeight() - 72f);
        batch.end();
    }

    private void renderStateOverlay(float delta) {
        if (gameState == GameState.PLAYING || gameState == GameState.DEFEAT
                || gameState == GameState.VICTORY) {
            return;
        }

        if (gameState == GameState.PAUSED) {
            pauseBackgroundRenderer.render();
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        hudRenderer.begin(ShapeRenderer.ShapeType.Filled);
        hudRenderer.setColor(0f, 0f, 0f, gameState == GameState.PAUSED ? 0.38f : 0.72f);
        hudRenderer.rect(0f, 0f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        hudRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        if (gameState == GameState.PAUSED) {
            pauseStage.act(Math.min(delta, 1f / 15f));
            pauseStage.draw();
            return;
        }

    }

    private void renderDebugText() {
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "RetroDungeon - level loaded from " + LEVEL_PATH, 24f, Gdx.graphics.getHeight() - 24f);
        font.draw(batch, "WASD/Arrows: move, Q/E or Left/Right: rotate, Space/LMB: shoot, Z: restart",
            24f, Gdx.graphics.getHeight() - 48f);
        font.draw(batch, "State=" + gameState + " FPS=" + Gdx.graphics.getFramesPerSecond(),
            24f, Gdx.graphics.getHeight() - 72f);
        font.draw(batch, "Player x=" + format(player.getX()) + " y=" + format(player.getY())
            + " angle=" + format(player.getAngle()), 24f, Gdx.graphics.getHeight() - 96f);
        WeaponSlot activeWeapon = weaponInventory.getActiveWeapon();
        font.draw(batch, "HP=" + player.getHealth() + " Armor=" + player.getArmor() + " Ammo="
                + activeWeapon.getWeapon().getReserveAmmo(),
            24f, Gdx.graphics.getHeight() - 120f);
        font.draw(batch, activeWeapon.getWeapon().getName() + " shells=" + activeWeapon.getWeapon().getLoadedShells()
                + " Enemies alive=" + countAliveEnemies()
                + "/" + enemies.size
                + " Projectiles=" + projectiles.size
                + " Pickups=" + countActivePickups(),
            24f, Gdx.graphics.getHeight() - 144f);
        if (activeWeapon.getWeapon().getLastShot().isFired()
                && activeWeapon.getWeapon().getLastShot().getWallHit() != null) {
            font.draw(batch, "Last shot wall distance="
                    + format(activeWeapon.getWeapon().getLastShot().getWallHit().getDistance()),
                24f, Gdx.graphics.getHeight() - 168f);
        }
        batch.end();
    }

    private int countAliveEnemies() {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                count++;
            }
        }
        return count;
    }

    private int countActivePickups() {
        int count = 0;
        for (Pickup pickup : pickups) {
            if (pickup.isActive()) {
                count++;
            }
        }
        return count;
    }

    private void renderWeaponHud() {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        float centerX = width * 0.5f;
        float centerY = height * 0.5f;

        hudRenderer.begin(ShapeRenderer.ShapeType.Filled);
        hudRenderer.setColor(0.95f, 0.9f, 0.65f, 1f);
        hudRenderer.rect(centerX - 1f, centerY - 9f, 2f, 18f);
        hudRenderer.rect(centerX - 9f, centerY - 1f, 18f, 2f);
        hudRenderer.end();
    }

    private void renderWeaponSprite() {
        batch.begin();
        weaponInventory.render(batch, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();
    }

    private void renderGameHud() {
        gameHudRenderer.render(batch, player, weaponInventory.getActiveWeapon(), Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(), isMobile());
    }

    private void renderIntroMessage() {
        float typingDuration = INTRO_MESSAGE.length() * INTRO_LETTER_INTERVAL;
        float fadeStart = typingDuration + INTRO_HOLD_TIME;
        if (introMessageTime >= fadeStart + INTRO_FADE_TIME) {
            return;
        }

        int visibleCharacters = Math.min(INTRO_MESSAGE.length(),
            Math.max(1, (int) (introMessageTime / INTRO_LETTER_INTERVAL) + 1));
        String visibleText = INTRO_MESSAGE.substring(0, visibleCharacters);
        float alpha = introMessageTime <= fadeStart
            ? 1f
            : 1f - (introMessageTime - fadeStart) / INTRO_FADE_TIME;

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        font.getData().setScale(5f);
        introLayout.setText(font, visibleText);
        batch.getProjectionMatrix().setToOrtho2D(0f, 0f, width, height);
        batch.begin();
        font.setColor(1f, 1f, 1f, alpha);
        font.draw(batch, visibleText, (width - introLayout.width) * 0.5f,
            height * 0.58f + introLayout.height * 0.5f);
        batch.end();
        font.setColor(Color.WHITE);
        font.getData().setScale(2f);
    }

    private void renderTouchControls() {
        if (!isMobile()) {
            return;
        }

        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        float baseX = touchInputController.isMoveActive() ? touchInputController.getMoveStartX() : width * 0.18f;
        float baseY = touchInputController.isMoveActive() ? touchInputController.getMoveStartY() : height * 0.22f;
        float knobX = touchInputController.isMoveActive() ? touchInputController.getMoveCurrentX() : baseX;
        float knobY = touchInputController.isMoveActive() ? touchInputController.getMoveCurrentY() : baseY;
        float radius = touchInputController.getStickRadius();

        float fireX = fireButtonX();
        float fireY = fireButtonY();
        float switchX = switchButtonX();
        Rectangle pauseBounds = gameHudRenderer.pauseButtonBounds(width, height);

        batch.getProjectionMatrix().setToOrtho2D(0f, 0f, width, height);
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(touchControlAssets.getStickBase(), baseX - radius, baseY - radius, radius * 2f, radius * 2f);
        float knobRadius = radius * 0.4f;
        batch.draw(touchControlAssets.getStickKnob(), knobX - knobRadius, knobY - knobRadius,
            knobRadius * 2f, knobRadius * 2f);
        batch.draw(touchControlAssets.getFireButton(), fireX - FIRE_BUTTON_RADIUS, fireY - FIRE_BUTTON_RADIUS,
            FIRE_BUTTON_RADIUS * 2f, FIRE_BUTTON_RADIUS * 2f);
        batch.setColor(1f, 1f, 1f, weaponInventory.canSwitch() ? 1f : 0.35f);
        batch.draw(touchControlAssets.getSwitchButton(), switchX - SWITCH_BUTTON_RADIUS,
            fireY - SWITCH_BUTTON_RADIUS, SWITCH_BUTTON_RADIUS * 2f, SWITCH_BUTTON_RADIUS * 2f);
        batch.setColor(Color.WHITE);
        batch.draw(touchControlAssets.getPauseButton(), pauseBounds.x, pauseBounds.y,
            pauseBounds.width, pauseBounds.height);
        batch.end();
    }

    private String format(float value) {
        return String.valueOf(Math.round(value * 100f) / 100f);
    }

    private boolean isMobile() {
        return Gdx.app.getType() == Application.ApplicationType.Android
            || Gdx.app.getType() == Application.ApplicationType.iOS;
    }

    @Override
    public void resize(int width, int height) {
        pauseStage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == pauseStage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        doomHudAssets.dispose();
        pauseStage.dispose();
        pauseBackgroundRenderer.dispose();
        pauseUiResources.dispose();
        touchControlAssets.dispose();
        batch.dispose();
        hudRenderer.dispose();
        if (weaponInventory != null) {
            weaponInventory.dispose();
        }
        enemySystem.dispose();
        worldRenderer.dispose();
    }
}
