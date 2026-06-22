package ru.alexberd.retrodungeon.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import ru.alexberd.retrodungeon.game.AudioManager;

public class AnimatedWeaponView {
    private final AudioManager audioManager;
    private final RenderFrame idleFrame;
    private final RenderFrame[] fireFrames;
    private final RenderFrame[] reloadFrames;
    private final SoundCue[] fireSoundCues;
    private final SoundCue[] reloadSoundCues;
    private final SoundCue[] dryFireSoundCues;
    private final SoundCue[] drawSoundCues;
    private final Array<Texture> textures;
    private final float frameDuration;
    private final float baseOffsetX;
    private final float baseOffsetY;
    private final float scaleDivisor;

    private boolean playing;
    private RenderFrame[] currentFrames;
    private SoundCue[] currentSoundCues;
    private float animationTime;

    public AnimatedWeaponView(AudioManager audioManager, WeaponViewDefinition definition) {
        this.audioManager = audioManager;
        frameDuration = definition.getFrameDuration();
        baseOffsetX = definition.getBaseOffsetX();
        baseOffsetY = definition.getBaseOffsetY();
        scaleDivisor = definition.getScaleDivisor();
        textures = new Array<>();
        idleFrame = loadFrame(definition.getIdleFrame());
        fireFrames = loadFrames(definition.getFireFrames());
        reloadFrames = loadFrames(definition.getReloadFrames());
        fireSoundCues = loadSoundCues(definition.getFireSounds());
        reloadSoundCues = loadSoundCues(definition.getReloadSounds());
        dryFireSoundCues = loadSoundCues(definition.getDryFireSounds());
        drawSoundCues = loadSoundCues(definition.getDrawSounds());
        currentFrames = fireFrames;
        currentSoundCues = fireSoundCues;
    }

    public void playFireOnly() {
        play(fireFrames, fireSoundCues);
    }

    public void playFireAndReload() {
        play(reloadFrames, reloadSoundCues);
    }

    public void playDryFire() {
        play(new RenderFrame[0], dryFireSoundCues);
    }

    public void playDrawSound() {
        play(new RenderFrame[0], drawSoundCues);
    }

    private void play(RenderFrame[] frames, SoundCue[] soundCues) {
        currentFrames = frames;
        currentSoundCues = soundCues;
        playing = true;
        animationTime = 0f;
        for (SoundCue cue : currentSoundCues) {
            cue.reset();
        }
        chooseRandomSoundCues();
        playDueSounds(0f, 0f);
    }

    public void reset() {
        playing = false;
        animationTime = 0f;
        for (SoundCue cue : fireSoundCues) {
            cue.reset();
        }
        for (SoundCue cue : reloadSoundCues) {
            cue.reset();
        }
        for (SoundCue cue : dryFireSoundCues) {
            cue.reset();
        }
        for (SoundCue cue : drawSoundCues) {
            cue.reset();
        }
    }

    public void update(float delta) {
        if (!playing) {
            return;
        }

        float previousTime = animationTime;
        animationTime += delta;
        playDueSounds(previousTime, animationTime);

        if (animationTime >= currentFrames.length * frameDuration) {
            playing = false;
            animationTime = 0f;
        }
    }

    public void render(SpriteBatch batch, int screenWidth, int screenHeight) {
        RenderFrame frame = currentFrame();
        float scale = screenHeight / scaleDivisor;
        float drawWidth = frame.region.getRegionWidth() * scale;
        float drawHeight = frame.region.getRegionHeight() * scale;
        float x = (screenWidth - drawWidth) * 0.5f + baseOffsetX + frame.offsetX * scale;
        float y = baseOffsetY * scale + frame.offsetY * scale;
        batch.draw(frame.region, x, y, drawWidth, drawHeight);
    }

    public void dispose() {
        for (SoundCue cue : fireSoundCues) {
            cue.dispose();
        }
        for (SoundCue cue : reloadSoundCues) {
            cue.dispose();
        }
        for (SoundCue cue : dryFireSoundCues) {
            cue.dispose();
        }
        for (SoundCue cue : drawSoundCues) {
            cue.dispose();
        }
        for (Texture texture : textures) {
            texture.dispose();
        }
    }

    private RenderFrame currentFrame() {
        if (!playing || currentFrames.length == 0) {
            return idleFrame;
        }

        int frameIndex = Math.min(currentFrames.length - 1, (int) (animationTime / frameDuration));
        return currentFrames[frameIndex];
    }

    private RenderFrame[] loadFrames(WeaponFrame[] frames) {
        RenderFrame[] renderFrames = new RenderFrame[frames.length];
        for (int i = 0; i < frames.length; i++) {
            renderFrames[i] = loadFrame(frames[i]);
        }
        return renderFrames;
    }

    private RenderFrame loadFrame(WeaponFrame frame) {
        Texture texture = new Texture(Gdx.files.internal(frame.getPath()));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.add(texture);
        return new RenderFrame(new TextureRegion(texture), frame.getOffsetX(), frame.getOffsetY());
    }

    private SoundCue[] loadSoundCues(SoundCueDefinition[] definitions) {
        SoundCue[] cues = new SoundCue[definitions.length];
        for (int i = 0; i < definitions.length; i++) {
            audioManager.preloadSound(definitions[i].path);
            cues[i] = new SoundCue(audioManager, definitions[i].path, definitions[i].time,
                definitions[i].randomGroup);
        }
        return cues;
    }

    private void playDueSounds(float previousTime, float currentTime) {
        for (SoundCue cue : currentSoundCues) {
            cue.playIfDue(previousTime, currentTime);
        }
    }

    private void chooseRandomSoundCues() {
        IntArray processedGroups = new IntArray();
        for (SoundCue cue : currentSoundCues) {
            int randomGroup = cue.getRandomGroup();
            if (randomGroup <= 0 || processedGroups.contains(randomGroup)) {
                continue;
            }

            Array<SoundCue> group = new Array<>();
            for (SoundCue candidate : currentSoundCues) {
                if (candidate.getRandomGroup() == randomGroup) {
                    candidate.disable();
                    group.add(candidate);
                }
            }
            group.get(MathUtils.random(group.size - 1)).enable();
            processedGroups.add(randomGroup);
        }
    }

    public static class SoundCueDefinition {
        private final String path;
        private final float time;
        private final int randomGroup;

        public SoundCueDefinition(String path, float time) {
            this(path, time, 0);
        }

        public SoundCueDefinition(String path, float time, int randomGroup) {
            this.path = path;
            this.time = time;
            this.randomGroup = randomGroup;
        }
    }

    private static class RenderFrame {
        private final TextureRegion region;
        private final float offsetX;
        private final float offsetY;

        private RenderFrame(TextureRegion region, float offsetX, float offsetY) {
            this.region = region;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
        }
    }

    private static class SoundCue {
        private final AudioManager audioManager;
        private final String path;
        private final float time;
        private final int randomGroup;
        private boolean played;
        private boolean enabled = true;

        private SoundCue(AudioManager audioManager, String path, float time) {
            this(audioManager, path, time, 0);
        }

        private SoundCue(AudioManager audioManager, String path, float time, int randomGroup) {
            this.audioManager = audioManager;
            this.path = path;
            this.time = time;
            this.randomGroup = randomGroup;
        }

        private void reset() {
            played = false;
            enabled = true;
        }

        private void playIfDue(float previousTime, float currentTime) {
            if (enabled && !played && time >= previousTime && time <= currentTime) {
                audioManager.playSound(path);
                played = true;
            }
        }

        private int getRandomGroup() {
            return randomGroup;
        }

        private void enable() {
            enabled = true;
        }

        private void disable() {
            enabled = false;
        }

        private void dispose() {
            // Sounds are owned and disposed by AudioManager.
        }
    }
}
