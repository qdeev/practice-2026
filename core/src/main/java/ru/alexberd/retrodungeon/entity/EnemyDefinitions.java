package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.utils.Array;

public class EnemyDefinitions {
    public static final EnemyDefinition PROFANE_ONE = new EnemyDefinition(
        "profaneone",
        'E',
        70,
        35,
        10,
        3.35f,
        7f,
        0.95f,
        1.15f,
        AttackType.MELEE,
        null,
        0.95f,
        0.95f,
        new EnemyViewDefinition(
            "textures/enemies/profaneone/BOSXA1.png",
            new String[] {
                "textures/enemies/profaneone/BOSXA1.png",
                "textures/enemies/profaneone/BOSXB1.png",
                "textures/enemies/profaneone/BOSXC1.png",
                "textures/enemies/profaneone/BOSXD1.png"
            },
            new String[] {
                "textures/enemies/profaneone/BOSXE1.png",
                "textures/enemies/profaneone/BOSXF1.png",
                "textures/enemies/profaneone/BOSXG1.png",
                "textures/enemies/profaneone/BOSXH1.png"
            },
            new String[] {
                "textures/enemies/profaneone/BOSXI0.png",
                "textures/enemies/profaneone/BOSXJ0.png",
                "textures/enemies/profaneone/BOSXK0.png",
                "textures/enemies/profaneone/BOSXL0.png",
                "textures/enemies/profaneone/BOSXM0.png",
                "textures/enemies/profaneone/BOSXN0.png",
                "textures/enemies/profaneone/BOSXO0.png"
            },
            0.11f,
            "sounds/enemies/profaneone/DSPROSEE.ogg",
            "sounds/enemies/profaneone/DSPSNHIT.ogg",
            "sounds/enemies/profaneone/DSPRODTH.ogg"
        ),
        0.24f,
        0.7f,
        0.9f,
        0.45f,
        0.25f,
        0.18f,
        0.95f,
        0.18f,
        0.12f,
        new DropDefinition[] {
            new DropDefinition(PickupDefinitions.AMMO_BOX, 0.35f),
            new DropDefinition(PickupDefinitions.MEDKIT, 0.3f),
            new DropDefinition(PickupDefinitions.ARMOR, 0.2f)
        }
    );

    public static final EnemyDefinition BASIC = PROFANE_ONE;

    public static final EnemyDefinition AGATHODEMON = new EnemyDefinition(
        "agathodemon",
        'A',
        70,
        35,
        0,
        0.75f,
        9f,
        0.85f,
        1.95f,
        AttackType.PROJECTILE,
        ProjectileDefinitions.AGATHODEMON_FIREBALL,
        7f,
        4.8f,
        new EnemyViewDefinition(
            "textures/enemies/agathodemon/AGAHA1.png",
            new String[] {
                "textures/enemies/agathodemon/AGAHB1.png",
                "textures/enemies/agathodemon/AGAHC1.png",
                "textures/enemies/agathodemon/AGAHD1.png",
                "textures/enemies/agathodemon/AGAHE1.png",
                "textures/enemies/agathodemon/AGAHF1.png"
            },
            new String[] {
                "textures/enemies/agathodemon/AGAHG0.png",
                "textures/enemies/agathodemon/AGAHH0.png",
                "textures/enemies/agathodemon/AGAHI0.png",
                "textures/enemies/agathodemon/AGAHJ0.png",
                "textures/enemies/agathodemon/AGAHK0.png",
                "textures/enemies/agathodemon/AGAHL0.png"
            },
            0.13f,
            "sounds/enemies/agathodemon/AGAT.ogg",
            "sounds/enemies/agathodemon/AGATATK.ogg",
            "sounds/enemies/agathodemon/AGATDTH.ogg"
        ),
        0.26f,
        0.7f,
        0.75f,
        0.35f,
        0.25f,
        0.5f,
        0.85f,
        0.2f,
        0.95f,
        new DropDefinition[] {
            new DropDefinition(PickupDefinitions.AMMO_BOX, 0.45f),
            new DropDefinition(PickupDefinitions.MEDKIT, 0.25f),
            new DropDefinition(PickupDefinitions.ARMOR, 0.15f)
        }
    );

    private static final Array<EnemyDefinition> ALL = new Array<>();

    static {
        ALL.add(PROFANE_ONE);
        ALL.add(AGATHODEMON);
    }

    private EnemyDefinitions() {
    }

    public static boolean isEnemySymbol(char symbol) {
        return bySymbol(symbol) != null;
    }

    public static EnemyDefinition bySymbol(char symbol) {
        for (EnemyDefinition definition : ALL) {
            if (symbol == definition.getMapSymbol()) {
                return definition;
            }
        }
        return null;
    }
}
