package ru.alexberd.retrodungeon.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import ru.alexberd.retrodungeon.entity.WeaponSlot;
import ru.alexberd.retrodungeon.world.Player;

public class GameHudRenderer {
    private static final float REFERENCE_HEIGHT = 540f;
    private static final float HUD_VERTICAL_OFFSET = 8f;
    private static final float BASE_SCALE = 4.5f;
    private static final float MIN_SCALE = 1.8f;
    private static final float MAX_SCALE = 5f;
    private static final float PANEL_WIDTH = 58f;
    private static final float PANEL_HEIGHT = 32f;
    private static final float EDGE_MARGIN = 20f;
    private static final float PANEL_GAP = 6f;
    private static final float FACE_PANEL_WIDTH = 34f;
    private static final float PAUSE_PANEL_WIDTH = FACE_PANEL_WIDTH;
    private final TextureRegion healthPanel;
    private final TextureRegion armorPanel;
    private final TextureRegion ammoPanel;
    private final TextureRegion facePanel;
    private final DoomFaceController faceController;
    private final BitmapFont numberFont;
    private final BitmapFont symbolFont;
    private final GlyphLayout layout;

    public GameHudRenderer(DoomHudAssets assets) {
        healthPanel = assets.healthPanel();
        armorPanel = assets.armorPanel();
        ammoPanel = assets.ammoPanel();
        facePanel = assets.facePanel();
        faceController = new DoomFaceController(assets);
        numberFont = assets.getLargeNumberFont();
        symbolFont = assets.getFont();
        layout = new GlyphLayout();
    }

    public void update(float delta, Player player, WeaponSlot activeWeapon) {
        faceController.update(delta, player, activeWeapon);
    }

    public void render(SpriteBatch batch, Player player, WeaponSlot activeWeapon, int screenWidth, int screenHeight,
                       boolean mobile) {
        float scale = hudScale(screenHeight);
        float panelWidth = PANEL_WIDTH * scale;
        float panelHeight = PANEL_HEIGHT * scale;
        float margin = EDGE_MARGIN * scale;
        float gap = PANEL_GAP * scale;
        float top = screenHeight - margin + HUD_VERTICAL_OFFSET * scale;

        batch.getProjectionMatrix().setToOrtho2D(0f, 0f, screenWidth, screenHeight);
        batch.begin();

        float leftX = margin;
        float healthY = top - panelHeight;
        float armorY = healthY - gap - panelHeight;
        drawPanel(batch, healthPanel, leftX, healthY, panelWidth, panelHeight);
        drawPanel(batch, armorPanel, leftX, armorY, panelWidth, panelHeight);
        drawLargeValue(batch, player.getHealth() + "%", leftX, healthY, panelWidth, panelHeight, scale);
        drawLargeValue(batch, player.getArmor() + "%", leftX, armorY, panelWidth, panelHeight, scale);

        float facePanelWidth = FACE_PANEL_WIDTH * scale;
        Rectangle pauseBounds = mobile ? pauseButtonBounds(screenWidth, screenHeight) : null;
        float right = pauseBounds == null ? screenWidth - margin : pauseBounds.x - gap;
        float ammoX = right - panelWidth;
        float faceX = ammoX - gap - facePanelWidth;
        float ammoY = top - panelHeight;
        drawPanel(batch, ammoPanel, ammoX, ammoY, panelWidth, panelHeight);
        drawAmmoValue(batch, activeWeapon.getWeapon().getLoadedShells(), activeWeapon.getWeapon().getReserveAmmo(),
            ammoX, ammoY,
            panelWidth, panelHeight, scale);
        drawPanel(batch, facePanel, faceX, ammoY, facePanelWidth, panelHeight);
        TextureRegion face = faceController.currentFrame(player);
        float faceWidth = face.getRegionWidth() * scale;
        float faceHeight = face.getRegionHeight() * scale;
        batch.draw(face, faceX + (facePanelWidth - faceWidth) * 0.5f,
            ammoY + (panelHeight - faceHeight) * 0.5f, faceWidth, faceHeight);

        batch.end();
    }

    private void drawPanel(SpriteBatch batch, TextureRegion panel, float x, float y, float width, float height) {
        batch.setColor(Color.WHITE);
        batch.draw(panel, x, y, width, height);
    }

    private void drawLargeValue(SpriteBatch batch, String text, float panelX, float panelY, float panelWidth,
                                float panelHeight, float scale) {
        float oldScaleX = numberFont.getData().scaleX;
        float oldScaleY = numberFont.getData().scaleY;
        numberFont.getData().setScale(scale);
        layout.setText(numberFont, text);
        float availableWidth = panelWidth - 6f * scale;
        if (layout.width > availableWidth) {
            numberFont.getData().setScale(scale * availableWidth / layout.width);
            layout.setText(numberFont, text);
        }

        numberFont.setColor(Color.WHITE);
        float x = panelX + (panelWidth - layout.width) * 0.5f;
        float y = panelY + (panelHeight + layout.height) * 0.5f + 4f * scale;
        numberFont.draw(batch, text, x, y);
        numberFont.getData().setScale(oldScaleX, oldScaleY);
    }

    private void drawAmmoValue(SpriteBatch batch, int loaded, int reserve, float panelX, float panelY,
                               float panelWidth, float panelHeight, float scale) {
        String loadedText = String.valueOf(loaded);
        String reserveText = String.valueOf(reserve);
        float oldNumberScaleX = numberFont.getData().scaleX;
        float oldNumberScaleY = numberFont.getData().scaleY;
        float oldSymbolScaleX = symbolFont.getData().scaleX;
        float oldSymbolScaleY = symbolFont.getData().scaleY;

        float numberScale = scale;
        float symbolScale = scale * 1.75f;
        numberFont.getData().setScale(numberScale);
        symbolFont.getData().setScale(symbolScale);
        float loadedWidth = textWidth(numberFont, loadedText);
        float slashWidth = textWidth(symbolFont, "/");
        float reserveWidth = textWidth(numberFont, reserveText);
        float totalWidth = loadedWidth + slashWidth + reserveWidth;
        float availableWidth = panelWidth - 6f * scale;
        if (totalWidth > availableWidth) {
            float fit = availableWidth / totalWidth;
            numberFont.getData().setScale(numberScale * fit);
            symbolFont.getData().setScale(symbolScale * fit);
            loadedWidth = textWidth(numberFont, loadedText);
            slashWidth = textWidth(symbolFont, "/");
            reserveWidth = textWidth(numberFont, reserveText);
            totalWidth = loadedWidth + slashWidth + reserveWidth;
        }
        float textHeight = Math.max(numberFont.getCapHeight(), symbolFont.getCapHeight());

        numberFont.setColor(Color.WHITE);
        symbolFont.setColor(Color.WHITE);
        float x = panelX + (panelWidth - totalWidth) * 0.5f;
        float y = panelY + (panelHeight + textHeight) * 0.5f + 4f * scale;
        numberFont.draw(batch, loadedText, x, y);
        x += loadedWidth;
        symbolFont.draw(batch, "/", x, y);
        x += slashWidth;
        numberFont.draw(batch, reserveText, x, y);

        numberFont.getData().setScale(oldNumberScaleX, oldNumberScaleY);
        symbolFont.getData().setScale(oldSymbolScaleX, oldSymbolScaleY);
    }

    private float textWidth(BitmapFont font, String text) {
        layout.setText(font, text);
        return layout.width;
    }

    private float hudScale(int screenHeight) {
        return MathUtils.clamp(screenHeight / REFERENCE_HEIGHT * BASE_SCALE, MIN_SCALE, MAX_SCALE);
    }

    public Rectangle pauseButtonBounds(int screenWidth, int screenHeight) {
        float scale = hudScale(screenHeight);
        float margin = EDGE_MARGIN * scale;
        float verticalOffset = HUD_VERTICAL_OFFSET * scale;
        float height = PANEL_HEIGHT * scale;
        float width = PAUSE_PANEL_WIDTH * scale;
        return new Rectangle(screenWidth - margin - width,
            screenHeight - margin - height + verticalOffset, width, height);
    }
}
