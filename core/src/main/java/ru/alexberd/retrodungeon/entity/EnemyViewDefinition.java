package ru.alexberd.retrodungeon.entity;

public class EnemyViewDefinition {
    private final String idleFramePath;
    private final String[] walkFramePaths;
    private final String[] attackFramePaths;
    private final String[] deathFramePaths;
    private final float frameDuration;
    private final String activeSoundPath;
    private final String attackSoundPath;
    private final String deathSoundPath;

    public EnemyViewDefinition(String[] aliveFramePaths, String[] deathFramePaths, float frameDuration,
                               String activeSoundPath, String attackSoundPath, String deathSoundPath) {
        this(aliveFramePaths.length == 0 ? null : aliveFramePaths[0], aliveFramePaths, aliveFramePaths,
            deathFramePaths, frameDuration, activeSoundPath, attackSoundPath, deathSoundPath);
    }

    public EnemyViewDefinition(String idleFramePath, String[] attackFramePaths, String[] deathFramePaths,
                               float frameDuration, String activeSoundPath, String attackSoundPath,
                               String deathSoundPath) {
        this(idleFramePath, idleFramePath == null ? new String[0] : new String[] {idleFramePath}, attackFramePaths,
            deathFramePaths, frameDuration, activeSoundPath, attackSoundPath, deathSoundPath);
    }

    public EnemyViewDefinition(String idleFramePath, String[] walkFramePaths, String[] attackFramePaths,
                               String[] deathFramePaths, float frameDuration, String activeSoundPath,
                               String attackSoundPath, String deathSoundPath) {
        this.idleFramePath = idleFramePath;
        this.walkFramePaths = walkFramePaths;
        this.attackFramePaths = attackFramePaths;
        this.deathFramePaths = deathFramePaths;
        this.frameDuration = frameDuration;
        this.activeSoundPath = activeSoundPath;
        this.attackSoundPath = attackSoundPath;
        this.deathSoundPath = deathSoundPath;
    }

    public String getIdleFramePath() {
        return idleFramePath;
    }

    public String[] getWalkFramePaths() {
        return walkFramePaths;
    }

    public String[] getAttackFramePaths() {
        return attackFramePaths;
    }

    public String[] getDeathFramePaths() {
        return deathFramePaths;
    }

    public float getFrameDuration() {
        return frameDuration;
    }

    public String getActiveSoundPath() {
        return activeSoundPath;
    }

    public String getAttackSoundPath() {
        return attackSoundPath;
    }

    public String getDeathSoundPath() {
        return deathSoundPath;
    }
}
