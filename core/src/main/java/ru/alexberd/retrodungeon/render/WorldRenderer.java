package ru.alexberd.retrodungeon.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.ObjectMap;
import java.util.Comparator;
import ru.alexberd.retrodungeon.entity.Enemy;
import ru.alexberd.retrodungeon.entity.EnemyViewDefinition;
import ru.alexberd.retrodungeon.entity.Pickup;
import ru.alexberd.retrodungeon.entity.Projectile;
import ru.alexberd.retrodungeon.world.FloorCeilingDefinition;
import ru.alexberd.retrodungeon.world.Level;
import ru.alexberd.retrodungeon.world.Player;

/**
 * Отрисовывает игровой мир от первого лица.
 *
 * <p>Стены рисуются raycasting-столбцами, пол и потолок - shader-ом, а динамические
 * объекты отображаются как billboard-спрайты с учётом глубины стен.</p>
 */
public class WorldRenderer {
    private static final int COLUMN_WIDTH = 2;
    private static final String PORTAL_TEXTURE_PATH = "textures/exits/portal/portral.png";
    private static final float PORTAL_WIDTH_SCALE = 0.68f;
    private static final float PORTAL_HEIGHT_SCALE = 1.15f;
    private static final float PORTAL_FLOOR_OFFSET = 0.06f;
    private static final int PORTAL_BACKGROUND_THRESHOLD = 20;
    private static final float PROJECTILE_FRAME_DURATION = 0.08f;

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch spriteBatch;
    private final Raycaster raycaster;
    private final ObjectMap<String, Texture> textures;
    private Mesh floorCeilingMesh;
    private ShaderProgram floorCeilingShader;
    private float[] depthBuffer = new float[0];

    public WorldRenderer() {
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        raycaster = new Raycaster();
        textures = new ObjectMap<>();
    }

    public void render(Level level, Player player, Array<Enemy> enemies, Array<Projectile> projectiles,
                       Array<Pickup> pickups, boolean portalActive,
                       int screenWidth, int screenHeight) {
        ensureDepthBuffer(screenWidth);
        spriteBatch.getProjectionMatrix().setToOrtho2D(0f, 0f, screenWidth, screenHeight);
        shapeRenderer.setProjectionMatrix(spriteBatch.getProjectionMatrix());
        FloorCeilingDefinition floorCeilingDefinition = level.getFloorCeilingDefinition();
        drawBackground(floorCeilingDefinition, screenWidth, screenHeight);
        drawFloorAndCeiling(floorCeilingDefinition, player, screenWidth, screenHeight);
        drawWalls(level, player, screenWidth, screenHeight);
        drawBillboards(level, player, enemies, projectiles, pickups, portalActive, screenWidth, screenHeight);
    }

    private void drawBackground(FloorCeilingDefinition definition, int screenWidth, int screenHeight) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(definition.getCeilingFallbackRed(), definition.getCeilingFallbackGreen(),
            definition.getCeilingFallbackBlue(), 1f);
        shapeRenderer.rect(0f, screenHeight * 0.5f, screenWidth, screenHeight * 0.5f);
        shapeRenderer.setColor(definition.getFloorFallbackRed(), definition.getFloorFallbackGreen(),
            definition.getFloorFallbackBlue(), 1f);
        shapeRenderer.rect(0f, 0f, screenWidth, screenHeight * 0.5f);
        shapeRenderer.end();
    }

    private void drawWalls(Level level, Player player, int screenWidth, int screenHeight) {
        spriteBatch.begin();
        for (int x = 0; x < screenWidth; x += COLUMN_WIDTH) {
            float cameraX = 2f * x / (float) screenWidth - 1f;
            RaycastHit hit = raycaster.cast(level, player, cameraX);
            float wallHeight = screenHeight / hit.getDistance();
            float drawStart = (screenHeight - wallHeight) * 0.5f;
            float shade = shadeFor(hit);
            Texture texture = getTexture(hit.getWallDefinition().getTexturePath());
            int sourceX = Math.max(0, Math.min(texture.getWidth() - 1, (int) (hit.getWallX() * texture.getWidth())));

            for (int bufferX = x; bufferX < Math.min(screenWidth, x + COLUMN_WIDTH + 1); bufferX++) {
                // Depth buffer нужен спрайтам: так враги, предметы и портал могут
                // частично скрываться за стенами, а не рисоваться поверх всего.
                depthBuffer[bufferX] = hit.getDistance();
            }

            spriteBatch.setColor(shade, shade, shade, 1f);
            spriteBatch.draw(texture, x, drawStart, COLUMN_WIDTH + 1f, wallHeight,
                sourceX, 0, 1, texture.getHeight(), false, false);
        }
        spriteBatch.setColor(1f, 1f, 1f, 1f);
        spriteBatch.end();
    }

    private void drawFloorAndCeiling(FloorCeilingDefinition definition, Player player, int screenWidth,
                                     int screenHeight) {
        ensureFloorCeilingShader();
        if (floorCeilingShader == null || !floorCeilingShader.isCompiled()) {
            return;
        }

        Texture floorTexture = getTexture(definition.getFloorTexturePath());
        Texture ceilingTexture = getTexture(definition.getCeilingTexturePath());
        floorTexture.bind(0);
        ceilingTexture.bind(1);

        floorCeilingShader.bind();
        floorCeilingShader.setUniformi("u_floorTexture", 0);
        floorCeilingShader.setUniformi("u_ceilingTexture", 1);
        floorCeilingShader.setUniformf("u_resolution", screenWidth, screenHeight);
        floorCeilingShader.setUniformf("u_playerPosition", player.getX(), player.getY());
        floorCeilingShader.setUniformf("u_playerAngle", player.getAngle());
        floorCeilingShader.setUniformf("u_fov", raycaster.getFov());
        floorCeilingShader.setUniformf("u_maxDistance", raycaster.getMaxDistance());

        floorCeilingMesh.render(floorCeilingShader, GL20.GL_TRIANGLES);
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
    }

    private void drawBillboards(Level level, Player player, Array<Enemy> enemies, Array<Projectile> projectiles,
                                Array<Pickup> pickups, boolean portalActive, int screenWidth, int screenHeight) {
        Array<BillboardRenderItem> items = collectBillboards(level, player, enemies, projectiles, pickups,
            portalActive, screenWidth, screenHeight);
        // Рисуем дальние billboard-объекты первыми, чтобы ближние корректно
        // перекрывали их без отдельного z-buffer для спрайтов.
        items.sort(new Comparator<BillboardRenderItem>() {
            @Override
            public int compare(BillboardRenderItem first, BillboardRenderItem second) {
                return Float.compare(second.drawData.distance, first.drawData.distance);
            }
        });

        boolean spriteDrawing = false;
        boolean shapeDrawing = false;
        for (BillboardRenderItem item : items) {
            if (item.texturePath != null) {
                if (shapeDrawing) {
                    shapeRenderer.end();
                    shapeDrawing = false;
                }
                if (!spriteDrawing) {
                    spriteBatch.begin();
                    spriteDrawing = true;
                }
                drawClippedTexture(getTexture(item.texturePath), item.drawData, screenWidth);
            } else {
                if (spriteDrawing) {
                    spriteBatch.end();
                    spriteDrawing = false;
                }
                if (!shapeDrawing) {
                    shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                    shapeDrawing = true;
                }
                drawFallbackBillboard(item, screenWidth);
            }
        }

        if (spriteDrawing) {
            spriteBatch.end();
        }
        if (shapeDrawing) {
            shapeRenderer.end();
        }
    }

    private Array<BillboardRenderItem> collectBillboards(Level level, Player player, Array<Enemy> enemies,
                                                         Array<Projectile> projectiles, Array<Pickup> pickups,
                                                         boolean portalActive, int screenWidth, int screenHeight) {
        Array<BillboardRenderItem> items = new Array<>();
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }

            BillboardDrawData drawData = getBillboardDrawData(player, enemy.getX(), enemy.getY(),
                enemy.getDefinition().getWidthScale(), enemy.getDefinition().getHeightScale(), screenWidth,
                screenHeight);
            if (drawData == null) {
                continue;
            }

            EnemyViewDefinition viewDefinition = enemy.getDefinition().getViewDefinition();
            if (viewDefinition == null) {
                if (enemy.isAlive()) {
                    items.add(BillboardRenderItem.enemyFallback(enemy, drawData));
                }
                continue;
            }

            String[] framePaths = getEnemyFramePaths(enemy, viewDefinition);
            if (framePaths.length == 0) {
                continue;
            }

            int frameIndex;
            if (enemy.isDying()) {
                frameIndex = Math.min(framePaths.length - 1,
                    (int) (enemy.getDeathAnimationTime() / viewDefinition.getFrameDuration()));
            } else if (enemy.isAttackAnimating()) {
                frameIndex = Math.min(framePaths.length - 1,
                    (int) (enemy.getAttackAnimationTime() / viewDefinition.getFrameDuration()));
            } else {
                frameIndex = (int) (enemy.getAnimationTime() / viewDefinition.getFrameDuration()) % framePaths.length;
            }
            items.add(BillboardRenderItem.texture(framePaths[frameIndex], drawData));
        }

        for (Projectile projectile : projectiles) {
            BillboardDrawData drawData = getBillboardDrawData(player, projectile.getX(), projectile.getY(),
                projectile.getDefinition().getWidthScale(), projectile.getDefinition().getHeightScale(), screenWidth,
                screenHeight);
            if (drawData == null) {
                continue;
            }

            String[] framePaths = projectile.isExploding()
                ? projectile.getDefinition().getImpactFramePaths()
                : projectile.getDefinition().getFramePaths();
            if (framePaths.length == 0) {
                items.add(BillboardRenderItem.projectileFallback(projectile, drawData));
                continue;
            }

            int frameIndex;
            if (projectile.isExploding()) {
                frameIndex = Math.min(framePaths.length - 1,
                    (int) (projectile.getImpactAnimationTime() / PROJECTILE_FRAME_DURATION));
            } else {
                frameIndex = (int) (projectile.getAnimationTime() / PROJECTILE_FRAME_DURATION) % framePaths.length;
            }
            items.add(BillboardRenderItem.texture(framePaths[frameIndex], drawData));
        }

        for (Pickup pickup : pickups) {
            if (!pickup.isActive()) {
                continue;
            }

            BillboardDrawData drawData = getBillboardDrawData(player, pickup.getX(), pickup.getY(),
                pickup.getDefinition().getWidthScale(), pickup.getDefinition().getHeightScale(), screenWidth,
                screenHeight, true);
            if (drawData == null) {
                continue;
            }

            items.add(BillboardRenderItem.texture(pickup.getDefinition().getTexturePath(), drawData));
        }

        if (portalActive) {
            for (Vector2 exit : level.getExits()) {
                BillboardDrawData drawData = getBillboardDrawData(player, exit.x, exit.y, PORTAL_WIDTH_SCALE,
                    PORTAL_HEIGHT_SCALE, screenWidth, screenHeight, true);
                if (drawData != null) {
                    drawData = new BillboardDrawData(drawData.centerX, drawData.left,
                        drawData.bottom - drawData.height * PORTAL_FLOOR_OFFSET, drawData.width, drawData.height,
                        drawData.glow, drawData.distance);
                    items.add(BillboardRenderItem.texture(PORTAL_TEXTURE_PATH, drawData));
                }
            }
        }
        return items;
    }

    private void drawFallbackBillboard(BillboardRenderItem item, int screenWidth) {
        BillboardDrawData drawData = item.drawData;
        if (item.enemy != null) {
            Enemy enemy = item.enemy;
            float healthShade = Math.max(0.25f, enemy.getHealthRatio());
            if (enemy.isAlerted()) {
                shapeRenderer.setColor(enemy.getDefinition().getAlertedRed() * healthShade,
                    enemy.getDefinition().getAlertedGreen(), enemy.getDefinition().getAlertedBlue(), 1f);
            } else {
                shapeRenderer.setColor(enemy.getDefinition().getIdleRed() * healthShade,
                    enemy.getDefinition().getIdleGreen(), enemy.getDefinition().getIdleBlue(), 1f);
            }
            drawClippedRect(drawData, screenWidth);
            shapeRenderer.setColor(1f, 0.8f, 0.18f, 1f);
            drawClippedRect(new BillboardDrawData(drawData.centerX, drawData.left + drawData.width * 0.25f,
                drawData.bottom + drawData.height * 0.62f, drawData.width * 0.12f, drawData.height * 0.08f,
                drawData.glow, drawData.distance), screenWidth);
            drawClippedRect(new BillboardDrawData(drawData.centerX, drawData.left + drawData.width * 0.63f,
                drawData.bottom + drawData.height * 0.62f, drawData.width * 0.12f, drawData.height * 0.08f,
                drawData.glow, drawData.distance), screenWidth);
            return;
        }

        Projectile projectile = item.projectile;
        shapeRenderer.setColor(projectile.getDefinition().getRed() * drawData.glow,
            projectile.getDefinition().getGreen() * drawData.glow,
            projectile.getDefinition().getBlue() * drawData.glow,
            1f);
        drawClippedRect(drawData, screenWidth);
        shapeRenderer.setColor(1f, 0.82f, 0.18f, 1f);
        drawClippedRect(new BillboardDrawData(drawData.centerX, drawData.left + drawData.width * 0.28f,
            drawData.bottom + drawData.height * 0.28f, drawData.width * 0.44f, drawData.height * 0.44f,
            drawData.glow, drawData.distance), screenWidth);
    }

    private String[] getEnemyFramePaths(Enemy enemy, EnemyViewDefinition viewDefinition) {
        if (enemy.isDying()) {
            return viewDefinition.getDeathFramePaths();
        }
        if (enemy.isAttackAnimating()) {
            return viewDefinition.getAttackFramePaths();
        }
        if (enemy.isMoving() && viewDefinition.getWalkFramePaths().length > 0) {
            return viewDefinition.getWalkFramePaths();
        }
        String idleFramePath = viewDefinition.getIdleFramePath();
        if (idleFramePath == null) {
            return viewDefinition.getWalkFramePaths();
        }
        return new String[] {idleFramePath};
    }

    private void drawClippedTexture(Texture texture, BillboardDrawData drawData, int screenWidth) {
        int startX = Math.max(0, (int) Math.floor(drawData.left));
        int endX = Math.min(screenWidth - 1, (int) Math.ceil(drawData.left + drawData.width));
        for (int x = startX; x <= endX; x++) {
            if (drawData.distance >= depthBuffer[x]) {
                continue;
            }

            float relativeX = (x - drawData.left) / drawData.width;
            int sourceX = Math.max(0, Math.min(texture.getWidth() - 1, (int) (relativeX * texture.getWidth())));
            spriteBatch.draw(texture, x, drawData.bottom, 1f, drawData.height,
                sourceX, 0, 1, texture.getHeight(), false, false);
        }
    }

    private void drawClippedRect(BillboardDrawData drawData, int screenWidth) {
        int startX = Math.max(0, (int) Math.floor(drawData.left));
        int endX = Math.min(screenWidth - 1, (int) Math.ceil(drawData.left + drawData.width));
        for (int x = startX; x <= endX; x++) {
            if (drawData.distance < depthBuffer[x]) {
                shapeRenderer.rect(x, drawData.bottom, 1f, drawData.height);
            }
        }
    }

    private BillboardDrawData getBillboardDrawData(Player player, float objectX, float objectY, float widthScale,
                                                    float heightScale, int screenWidth, int screenHeight) {
        return getBillboardDrawData(player, objectX, objectY, widthScale, heightScale, screenWidth, screenHeight,
            false);
    }

    private BillboardDrawData getBillboardDrawData(Player player, float objectX, float objectY, float widthScale,
                                                    float heightScale, int screenWidth, int screenHeight,
                                                    boolean floorAnchored) {
        float dx = objectX - player.getX();
        float dy = objectY - player.getY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance <= 0.01f) {
            return null;
        }

        float angleToProjectile = (float) Math.atan2(dy, dx);
        float angleDelta = normalizeAngle(angleToProjectile - player.getAngle());
        if (Math.abs(angleDelta) > raycaster.getFov() * 0.55f) {
            return null;
        }

        float screenX = (0.5f + angleDelta / raycaster.getFov()) * screenWidth;
        int centerColumn = Math.max(0, Math.min(screenWidth - 1, Math.round(screenX)));
        if (distance >= depthBuffer[centerColumn]) {
            return null;
        }

        float projectileHeight = screenHeight / distance * heightScale;
        float projectileWidth = projectileHeight * widthScale;
        float left = screenX - projectileWidth * 0.5f;
        float bottom = floorAnchored
            ? screenHeight * 0.5f - screenHeight / distance * 0.5f
            : screenHeight * 0.5f - projectileHeight * 0.5f;
        float glow = Math.max(0.35f, 1f - distance / raycaster.getMaxDistance());
        return new BillboardDrawData(screenX, left, bottom, projectileWidth, projectileHeight, glow, distance);
    }

    private Texture getTexture(String path) {
        Texture texture = textures.get(path);
        if (texture == null) {
            texture = PORTAL_TEXTURE_PATH.equals(path) ? loadPortalTexture(path) : new Texture(path);
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(path, texture);
        }
        return texture;
    }

    private Texture loadPortalTexture(String path) {
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap transparent = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        transparent.setBlending(Pixmap.Blending.None);
        transparent.drawPixmap(source, 0, 0);

        // У портала исходный PNG без alpha-канала. Удаляем только чёрный фон,
        // связанный с краями изображения, чтобы тёмная середина портала сохранилась.
        int width = source.getWidth();
        int height = source.getHeight();
        boolean[] visited = new boolean[width * height];
        IntArray queue = new IntArray();
        for (int x = 0; x < width; x++) {
            enqueuePortalBackground(source, x, 0, width, height, visited, queue);
            enqueuePortalBackground(source, x, height - 1, width, height, visited, queue);
        }
        for (int y = 1; y < height - 1; y++) {
            enqueuePortalBackground(source, 0, y, width, height, visited, queue);
            enqueuePortalBackground(source, width - 1, y, width, height, visited, queue);
        }

        for (int cursor = 0; cursor < queue.size; cursor++) {
            int index = queue.get(cursor);
            int x = index % width;
            int y = index / width;
            transparent.drawPixel(x, y, source.getPixel(x, y) & 0xffffff00);
            enqueuePortalBackground(source, x - 1, y, width, height, visited, queue);
            enqueuePortalBackground(source, x + 1, y, width, height, visited, queue);
            enqueuePortalBackground(source, x, y - 1, width, height, visited, queue);
            enqueuePortalBackground(source, x, y + 1, width, height, visited, queue);
        }

        Texture texture = new Texture(transparent);
        transparent.dispose();
        source.dispose();
        return texture;
    }

    private void enqueuePortalBackground(Pixmap source, int x, int y, int width, int height, boolean[] visited,
                                         IntArray queue) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }

        int index = y * width + x;
        if (visited[index]) {
            return;
        }
        visited[index] = true;

        int pixel = source.getPixel(x, y);
        int red = pixel >>> 24 & 0xff;
        int green = pixel >>> 16 & 0xff;
        int blue = pixel >>> 8 & 0xff;
        if (Math.max(red, Math.max(green, blue)) <= PORTAL_BACKGROUND_THRESHOLD) {
            queue.add(index);
        }
    }

    private float shadeFor(RaycastHit hit) {
        float distanceShade = 1f - Math.min(hit.getDistance() / raycaster.getMaxDistance(), 0.85f);
        float sideShade = hit.isVerticalSide() ? 1f : 0.72f;
        return Math.max(0.12f, distanceShade * sideShade);
    }

    private void ensureFloorCeilingShader() {
        if (floorCeilingShader != null && floorCeilingMesh != null) {
            return;
        }

        ShaderProgram.pedantic = false;
        floorCeilingShader = new ShaderProgram(floorCeilingVertexShader(), floorCeilingFragmentShader());
        if (!floorCeilingShader.isCompiled()) {
            Gdx.app.error("WorldRenderer", "Floor/ceiling shader failed: " + floorCeilingShader.getLog());
            floorCeilingShader.dispose();
            floorCeilingShader = null;
            return;
        }

        floorCeilingMesh = new Mesh(true, 6, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"));
        floorCeilingMesh.setVertices(new float[] {
            -1f, -1f,
            1f, -1f,
            1f, 1f,
            -1f, -1f,
            1f, 1f,
            -1f, 1f
        });
    }

    private String floorCeilingVertexShader() {
        return "attribute vec2 a_position;\n"
            + "void main() {\n"
            + "    gl_Position = vec4(a_position, 0.0, 1.0);\n"
            + "}\n";
    }

    private String floorCeilingFragmentShader() {
        // Shader вычисляет floor/ceiling casting на GPU. Это сильно разгружает CPU
        // на Android по сравнению с ручной построчной отрисовкой.
        return "#ifdef GL_ES\n"
            + "precision mediump float;\n"
            + "#endif\n"
            + "uniform sampler2D u_floorTexture;\n"
            + "uniform sampler2D u_ceilingTexture;\n"
            + "uniform vec2 u_resolution;\n"
            + "uniform vec2 u_playerPosition;\n"
            + "uniform float u_playerAngle;\n"
            + "uniform float u_fov;\n"
            + "uniform float u_maxDistance;\n"
            + "void main() {\n"
            + "    float horizon = u_resolution.y * 0.5;\n"
            + "    float rowOffset = gl_FragCoord.y - horizon;\n"
            + "    if (abs(rowOffset) < 1.0) {\n"
            + "        gl_FragColor = vec4(0.07, 0.065, 0.07, 1.0);\n"
            + "        return;\n"
            + "    }\n"
            + "    vec2 direction = vec2(cos(u_playerAngle), sin(u_playerAngle));\n"
            + "    float planeLength = tan(u_fov * 0.5);\n"
            + "    vec2 plane = vec2(-direction.y, direction.x) * planeLength;\n"
            + "    float cameraX = gl_FragCoord.x / u_resolution.x * 2.0 - 1.0;\n"
            + "    vec2 ray = direction + plane * cameraX;\n"
            + "    float rowDistance = horizon / abs(rowOffset);\n"
            + "    vec2 worldPosition = u_playerPosition + ray * rowDistance;\n"
            + "    vec2 uv = fract(worldPosition);\n"
            + "    float shade = max(0.16, 1.0 - min(rowDistance / u_maxDistance, 0.82));\n"
            + "    if (rowOffset < 0.0) {\n"
            + "        vec4 color = texture2D(u_floorTexture, uv);\n"
            + "        gl_FragColor = vec4(color.rgb * vec3(shade * 0.82, shade * 0.78, shade * 0.7), color.a);\n"
            + "    } else {\n"
            + "        vec4 color = texture2D(u_ceilingTexture, uv);\n"
            + "        gl_FragColor = vec4(color.rgb * vec3(shade * 0.58, shade * 0.6, shade * 0.68), color.a);\n"
            + "    }\n"
            + "}\n";
    }

    private void ensureDepthBuffer(int screenWidth) {
        if (depthBuffer.length != screenWidth) {
            depthBuffer = new float[screenWidth];
        }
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

    public void dispose() {
        shapeRenderer.dispose();
        spriteBatch.dispose();
        if (floorCeilingMesh != null) {
            floorCeilingMesh.dispose();
        }
        if (floorCeilingShader != null) {
            floorCeilingShader.dispose();
        }
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }

    private static class BillboardRenderItem {
        private final String texturePath;
        private final Enemy enemy;
        private final Projectile projectile;
        private final BillboardDrawData drawData;

        private BillboardRenderItem(String texturePath, Enemy enemy, Projectile projectile,
                                    BillboardDrawData drawData) {
            this.texturePath = texturePath;
            this.enemy = enemy;
            this.projectile = projectile;
            this.drawData = drawData;
        }

        private static BillboardRenderItem texture(String texturePath, BillboardDrawData drawData) {
            return new BillboardRenderItem(texturePath, null, null, drawData);
        }

        private static BillboardRenderItem enemyFallback(Enemy enemy, BillboardDrawData drawData) {
            return new BillboardRenderItem(null, enemy, null, drawData);
        }

        private static BillboardRenderItem projectileFallback(Projectile projectile, BillboardDrawData drawData) {
            return new BillboardRenderItem(null, null, projectile, drawData);
        }
    }

    private static class BillboardDrawData {
        private final float centerX;
        private final float left;
        private final float bottom;
        private final float width;
        private final float height;
        private final float glow;
        private final float distance;

        private BillboardDrawData(float centerX, float left, float bottom, float width, float height, float glow,
                                  float distance) {
            this.centerX = centerX;
            this.left = left;
            this.bottom = bottom;
            this.width = width;
            this.height = height;
            this.glow = glow;
            this.distance = distance;
        }
    }
}
