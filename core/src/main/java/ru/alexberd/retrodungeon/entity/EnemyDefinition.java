package ru.alexberd.retrodungeon.entity;

public class EnemyDefinition {
    private final String id;
    private final char mapSymbol;
    private final int maxHealth;
    private final int shotDamage;
    private final int attackDamage;
    private final float moveSpeed;
    private final float detectionDistance;
    private final float attackDistance;
    private final float attackCooldown;
    private final AttackType attackType;
    private final ProjectileDefinition projectileDefinition;
    private final float preferredAttackDistance;
    private final float projectileAttackDistance;
    private final EnemyViewDefinition viewDefinition;
    private final float collisionRadius;
    private final float widthScale;
    private final float heightScale;
    private final float idleRed;
    private final float idleGreen;
    private final float idleBlue;
    private final float alertedRed;
    private final float alertedGreen;
    private final float alertedBlue;
    private final DropDefinition[] dropTable;

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, float widthScale,
                           float heightScale, float idleRed, float idleGreen, float idleBlue, float alertedRed,
                           float alertedGreen, float alertedBlue) {
        this(id, mapSymbol, maxHealth, shotDamage, attackDamage, moveSpeed, detectionDistance, attackDistance,
            attackCooldown, AttackType.MELEE, null, attackDistance, null, widthScale, heightScale, idleRed,
            idleGreen, idleBlue, alertedRed, alertedGreen, alertedBlue);
    }

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, AttackType attackType,
                           ProjectileDefinition projectileDefinition, float projectileAttackDistance, float widthScale,
                           float heightScale, float idleRed, float idleGreen, float idleBlue, float alertedRed,
                           float alertedGreen, float alertedBlue) {
        this(id, mapSymbol, maxHealth, shotDamage, attackDamage, moveSpeed, detectionDistance, attackDistance,
            attackCooldown, attackType, projectileDefinition, projectileAttackDistance, null, widthScale, heightScale,
            idleRed, idleGreen, idleBlue, alertedRed, alertedGreen, alertedBlue);
    }

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, AttackType attackType,
                           ProjectileDefinition projectileDefinition, float projectileAttackDistance,
                           EnemyViewDefinition viewDefinition, float widthScale, float heightScale, float idleRed,
                           float idleGreen, float idleBlue, float alertedRed, float alertedGreen, float alertedBlue) {
        this(id, mapSymbol, maxHealth, shotDamage, attackDamage, moveSpeed, detectionDistance, attackDistance,
            attackCooldown, attackType, projectileDefinition, projectileAttackDistance, viewDefinition, 0.22f,
            widthScale, heightScale, idleRed, idleGreen, idleBlue, alertedRed, alertedGreen, alertedBlue);
    }

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, AttackType attackType,
                           ProjectileDefinition projectileDefinition, float projectileAttackDistance,
                           EnemyViewDefinition viewDefinition, float collisionRadius, float widthScale,
                           float heightScale, float idleRed, float idleGreen, float idleBlue, float alertedRed,
                           float alertedGreen, float alertedBlue) {
        this(id, mapSymbol, maxHealth, shotDamage, attackDamage, moveSpeed, detectionDistance, attackDistance,
            attackCooldown, attackType, projectileDefinition, projectileAttackDistance,
            projectileAttackDistance * 0.72f, viewDefinition, collisionRadius, widthScale, heightScale, idleRed,
            idleGreen, idleBlue, alertedRed, alertedGreen, alertedBlue);
    }

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, AttackType attackType,
                           ProjectileDefinition projectileDefinition, float projectileAttackDistance,
                           float preferredAttackDistance, EnemyViewDefinition viewDefinition, float collisionRadius,
                           float widthScale, float heightScale, float idleRed, float idleGreen, float idleBlue,
                           float alertedRed, float alertedGreen, float alertedBlue) {
        this(id, mapSymbol, maxHealth, shotDamage, attackDamage, moveSpeed, detectionDistance, attackDistance,
            attackCooldown, attackType, projectileDefinition, projectileAttackDistance, preferredAttackDistance,
            viewDefinition, collisionRadius, widthScale, heightScale, idleRed, idleGreen, idleBlue, alertedRed,
            alertedGreen, alertedBlue, new DropDefinition[0]);
    }

    public EnemyDefinition(String id, char mapSymbol, int maxHealth, int shotDamage, int attackDamage, float moveSpeed,
                           float detectionDistance, float attackDistance, float attackCooldown, AttackType attackType,
                           ProjectileDefinition projectileDefinition, float projectileAttackDistance,
                           float preferredAttackDistance, EnemyViewDefinition viewDefinition, float collisionRadius,
                           float widthScale, float heightScale, float idleRed, float idleGreen, float idleBlue,
                           float alertedRed, float alertedGreen, float alertedBlue, DropDefinition[] dropTable) {
        this.id = id;
        this.mapSymbol = mapSymbol;
        this.maxHealth = maxHealth;
        this.shotDamage = shotDamage;
        this.attackDamage = attackDamage;
        this.moveSpeed = moveSpeed;
        this.detectionDistance = detectionDistance;
        this.attackDistance = attackDistance;
        this.attackCooldown = attackCooldown;
        this.attackType = attackType;
        this.projectileDefinition = projectileDefinition;
        this.preferredAttackDistance = preferredAttackDistance;
        this.projectileAttackDistance = projectileAttackDistance;
        this.viewDefinition = viewDefinition;
        this.collisionRadius = collisionRadius;
        this.widthScale = widthScale;
        this.heightScale = heightScale;
        this.idleRed = idleRed;
        this.idleGreen = idleGreen;
        this.idleBlue = idleBlue;
        this.alertedRed = alertedRed;
        this.alertedGreen = alertedGreen;
        this.alertedBlue = alertedBlue;
        this.dropTable = dropTable;
    }

    public String getId() {
        return id;
    }

    public char getMapSymbol() {
        return mapSymbol;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getShotDamage() {
        return shotDamage;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public float getMoveSpeed() {
        return moveSpeed;
    }

    public float getDetectionDistance() {
        return detectionDistance;
    }

    public float getAttackDistance() {
        return attackDistance;
    }

    public float getAttackCooldown() {
        return attackCooldown;
    }

    public AttackType getAttackType() {
        return attackType;
    }

    public ProjectileDefinition getProjectileDefinition() {
        return projectileDefinition;
    }

    public float getPreferredAttackDistance() {
        return preferredAttackDistance;
    }

    public float getProjectileAttackDistance() {
        return projectileAttackDistance;
    }

    public EnemyViewDefinition getViewDefinition() {
        return viewDefinition;
    }

    public float getCollisionRadius() {
        return collisionRadius;
    }

    public float getWidthScale() {
        return widthScale;
    }

    public float getHeightScale() {
        return heightScale;
    }

    public float getIdleRed() {
        return idleRed;
    }

    public float getIdleGreen() {
        return idleGreen;
    }

    public float getIdleBlue() {
        return idleBlue;
    }

    public float getAlertedRed() {
        return alertedRed;
    }

    public float getAlertedGreen() {
        return alertedGreen;
    }

    public float getAlertedBlue() {
        return alertedBlue;
    }

    public DropDefinition[] getDropTable() {
        return dropTable;
    }
}
