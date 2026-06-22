package ru.alexberd.retrodungeon.render;

public class WeaponViewDefinition {
    private final WeaponFrame idleFrame;
    private final WeaponFrame[] fireFrames;
    private final WeaponFrame[] reloadFrames;
    private final AnimatedWeaponView.SoundCueDefinition[] fireSounds;
    private final AnimatedWeaponView.SoundCueDefinition[] reloadSounds;
    private final AnimatedWeaponView.SoundCueDefinition[] dryFireSounds;
    private final AnimatedWeaponView.SoundCueDefinition[] drawSounds;
    private final float frameDuration;
    private final float baseOffsetX;
    private final float baseOffsetY;
    private final float scaleDivisor;

    public WeaponViewDefinition(WeaponFrame idleFrame, WeaponFrame[] fireFrames, WeaponFrame[] reloadFrames,
                                AnimatedWeaponView.SoundCueDefinition[] fireSounds,
                                AnimatedWeaponView.SoundCueDefinition[] reloadSounds,
                                float frameDuration, float baseOffsetX, float baseOffsetY, float scaleDivisor) {
        this(idleFrame, fireFrames, reloadFrames, fireSounds, reloadSounds,
            new AnimatedWeaponView.SoundCueDefinition[0], new AnimatedWeaponView.SoundCueDefinition[0],
            frameDuration, baseOffsetX, baseOffsetY, scaleDivisor);
    }

    public WeaponViewDefinition(WeaponFrame idleFrame, WeaponFrame[] fireFrames, WeaponFrame[] reloadFrames,
                                AnimatedWeaponView.SoundCueDefinition[] fireSounds,
                                AnimatedWeaponView.SoundCueDefinition[] reloadSounds,
                                AnimatedWeaponView.SoundCueDefinition[] dryFireSounds,
                                AnimatedWeaponView.SoundCueDefinition[] drawSounds,
                                float frameDuration, float baseOffsetX, float baseOffsetY, float scaleDivisor) {
        this.idleFrame = idleFrame;
        this.fireFrames = fireFrames;
        this.reloadFrames = reloadFrames;
        this.fireSounds = fireSounds;
        this.reloadSounds = reloadSounds;
        this.dryFireSounds = dryFireSounds;
        this.drawSounds = drawSounds;
        this.frameDuration = frameDuration;
        this.baseOffsetX = baseOffsetX;
        this.baseOffsetY = baseOffsetY;
        this.scaleDivisor = scaleDivisor;
    }

    public static WeaponViewDefinition coachgun() {
        String base = "textures/weapons/coachgun/";
        WeaponFrame[] fireFrames = new WeaponFrame[] {
            new WeaponFrame(base + "COCHB0.png", 0f, -7f),
            new WeaponFrame(base + "COCHC0.png", 0f, -9f),
            new WeaponFrame(base + "COCHD0.png", 0f, -4f)
        };
        WeaponFrame[] reloadFrames = new WeaponFrame[] {
            new WeaponFrame(base + "COCHB0.png", 0f, -7f),
            new WeaponFrame(base + "COCHC0.png", 0f, -9f),
            new WeaponFrame(base + "COCHD0.png", 0f, -4f),
            new WeaponFrame(base + "COCHE0.png"),
            new WeaponFrame(base + "COCHF0.png"),
            new WeaponFrame(base + "COCHG0.png"),
            new WeaponFrame(base + "COCHH0.png"),
            new WeaponFrame(base + "COCHI0.png"),
            new WeaponFrame(base + "COCHJ0.png"),
            new WeaponFrame(base + "COCHK0.png"),
            new WeaponFrame(base + "COCHL0.png"),
            new WeaponFrame(base + "COCHM0.png"),
            new WeaponFrame(base + "COCHN0.png"),
            new WeaponFrame(base + "COCHO0.png"),
            new WeaponFrame(base + "COCHP0.png"),
            new WeaponFrame(base + "COCHQ0.png"),
            new WeaponFrame(base + "COCHR0.png"),
            new WeaponFrame(base + "COCHS0.png"),
            new WeaponFrame(base + "COCHT0.png"),
            new WeaponFrame(base + "COCHU0.png"),
            new WeaponFrame(base + "COCHV0.png"),
            new WeaponFrame(base + "COCHW0.png"),
            new WeaponFrame(base + "COCHX0.png")
        };

        return new WeaponViewDefinition(
            new WeaponFrame(base + "COCHA0.png"),
            fireFrames,
            reloadFrames,
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/coachgun/DSCOCHFG.ogg", 0f)
            },
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/coachgun/DSCOCHFG.ogg", 0f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/coachgun/DSCOCHR1.ogg", 0.48f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/coachgun/DSCOCHR2.ogg", 0.72f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/coachgun/DSCOCHR3.ogg", 0.94f)
            },
            0.055f,
            56f,
            -7f,
            140f
        );
    }

    public static WeaponViewDefinition magnum() {
        String base = "textures/weapons/magnum/";
        WeaponFrame[] fireFrames = new WeaponFrame[] {
            new WeaponFrame(base + "REVFA0.png", 1f, 0f),
            new WeaponFrame(base + "REVOB0.png", 3f, -1f),
            new WeaponFrame(base + "REVOC0.png", 5f, -2f),
            new WeaponFrame(base + "REVOD0.png", 7f, -2f),
            new WeaponFrame(base + "REVQD0.png", 5f, -1f),
            new WeaponFrame(base + "REVQC0.png", 3f, 0f),
            new WeaponFrame(base + "REVQB0.png", 1f, 0f),
            new WeaponFrame(base + "REVQA0.png")
        };
        WeaponFrame[] reloadFrames = new WeaponFrame[] {
            new WeaponFrame(base + "REVFA0.png", 1f, 0f),
            new WeaponFrame(base + "REVOB0.png", 3f, -1f),
            new WeaponFrame(base + "REVOC0.png", 5f, -2f),
            new WeaponFrame(base + "REVOD0.png", 7f, -2f),
            new WeaponFrame(base + "REVQD0.png", 5f, -1f),
            new WeaponFrame(base + "REVQC0.png", 3f, 0f),
            new WeaponFrame(base + "REVQB0.png", 1f, 0f),
            new WeaponFrame(base + "REVQA0.png"),
            new WeaponFrame(base + "REVRA0.png"),
            new WeaponFrame(base + "REVRB0.png"),
            new WeaponFrame(base + "REVRC0.png"),
            new WeaponFrame(base + "REVRD0.png"),
            new WeaponFrame(base + "REVRE0.png"),
            new WeaponFrame(base + "REVRF0.png"),
            new WeaponFrame(base + "REVRG0.png"),
            new WeaponFrame(base + "REVRH0.png"),
            new WeaponFrame(base + "REVRI0.png"),
            new WeaponFrame(base + "REVRJ0.png"),
            new WeaponFrame(base + "REVRK0.png"),
            new WeaponFrame(base + "REVRL0.png"),
            new WeaponFrame(base + "REVRM0.png"),
            new WeaponFrame(base + "REVRN0.png"),
            new WeaponFrame(base + "REVRO0.png"),
            new WeaponFrame(base + "REVRP0.png"),
            new WeaponFrame(base + "REVRQ0.png"),
            new WeaponFrame(base + "REVRR0.png"),
            new WeaponFrame(base + "REVRS0.png"),
            new WeaponFrame(base + "REVRT0.png"),
            new WeaponFrame(base + "REVRU0.png"),
            new WeaponFrame(base + "REVRV0.png"),
            new WeaponFrame(base + "REVRW0.png"),
            new WeaponFrame(base + "REVRX0.png"),
            new WeaponFrame(base + "REVRY0.png")
        };

        return new WeaponViewDefinition(
            new WeaponFrame(base + "REVQA0.png"),
            fireFrames,
            reloadFrames,
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/PFIRE_01.ogg", 0f, 1),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/PFIRE_02.ogg", 0f, 1),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/PFIRE_03.ogg", 0f, 1)
            },
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/PFIRE_01.ogg", 0f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/CHAMB.ogg", 0.48f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/DCASIN1.ogg", 0.9f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/DCASIN2.ogg", 1.08f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/DCASIN3.ogg", 1.26f),
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/SNAP.ogg", 1.58f)
            },
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/DRYFIRE.ogg", 0f)
            },
            new AnimatedWeaponView.SoundCueDefinition[] {
                new AnimatedWeaponView.SoundCueDefinition("sounds/weapons/magnum/DRAW.ogg", 0f)
            },
            0.055f,
            25f,
            -25f,
            125f
        );
    }

    public WeaponFrame getIdleFrame() {
        return idleFrame;
    }

    public WeaponFrame[] getFireFrames() {
        return fireFrames;
    }

    public WeaponFrame[] getReloadFrames() {
        return reloadFrames;
    }

    public AnimatedWeaponView.SoundCueDefinition[] getFireSounds() {
        return fireSounds;
    }

    public AnimatedWeaponView.SoundCueDefinition[] getReloadSounds() {
        return reloadSounds;
    }

    public AnimatedWeaponView.SoundCueDefinition[] getDryFireSounds() {
        return dryFireSounds;
    }

    public AnimatedWeaponView.SoundCueDefinition[] getDrawSounds() {
        return drawSounds;
    }

    public float getFrameDuration() {
        return frameDuration;
    }

    public float getBaseOffsetX() {
        return baseOffsetX;
    }

    public float getBaseOffsetY() {
        return baseOffsetY;
    }

    public float getScaleDivisor() {
        return scaleDivisor;
    }
}
