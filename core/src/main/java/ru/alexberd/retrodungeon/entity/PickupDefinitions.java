package ru.alexberd.retrodungeon.entity;

import com.badlogic.gdx.utils.Array;

public class PickupDefinitions {
    public static final PickupDefinition MEDKIT = new PickupDefinition(
        "medkit",
        'h',
        PickupType.HEALTH,
        25,
        0.55f,
        "textures/pickups/MEDPA0.png",
        0.58f,
        0.3f
    );

    public static final PickupDefinition AMMO_BOX = new PickupDefinition(
        "ammo_box",
        'm',
        PickupType.AMMO,
        8,
        0.55f,
        "textures/pickups/AMOKA0.png",
        0.58f,
        0.3f
    );

    public static final PickupDefinition ARMOR = new PickupDefinition(
        "armor",
        'b',
        PickupType.ARMOR,
        35,
        0.55f,
        "textures/pickups/ARM4A0.png",
        0.58f,
        0.3f
    );

    public static final PickupDefinition COACHGUN = new PickupDefinition(
        "coachgun_pickup",
        'g',
        PickupType.WEAPON,
        0,
        0.55f,
        "textures/weapons/coachgun/COCPA0.png",
        0.68f,
        0.34f,
        WeaponDefinition.coachgun()
    );

    public static final PickupDefinition MAGNUM = new PickupDefinition(
        "magnum_pickup",
        'M',
        PickupType.WEAPON,
        0,
        0.55f,
        "textures/weapons/magnum/REVIA0.png",
        0.68f,
        0.34f,
        WeaponDefinition.magnum()
    );

    private static final Array<PickupDefinition> ALL = new Array<>();

    static {
        ALL.add(MEDKIT);
        ALL.add(AMMO_BOX);
        ALL.add(ARMOR);
        ALL.add(COACHGUN);
        ALL.add(MAGNUM);
    }

    private PickupDefinitions() {
    }

    public static boolean isPickupSymbol(char symbol) {
        return bySymbol(symbol) != null;
    }

    public static PickupDefinition bySymbol(char symbol) {
        for (PickupDefinition definition : ALL) {
            if (definition.getMapSymbol() == symbol) {
                return definition;
            }
        }
        return null;
    }
}
