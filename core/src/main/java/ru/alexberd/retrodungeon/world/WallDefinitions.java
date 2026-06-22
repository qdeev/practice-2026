package ru.alexberd.retrodungeon.world;

import com.badlogic.gdx.utils.Array;

public class WallDefinitions {
    public static final WallDefinition BASIC_BRICK = new WallDefinition(
        "basic_brick",
        '#',
        "textures/walls/C2BRIK03.png",
        0.62f,
        0.48f,
        0.36f
    );

    public static final WallDefinition BROWN_BRICK = new WallDefinition(
        "brown_brick",
        '1',
        "textures/walls/C2BRKL08.png",
        0.58f,
        0.43f,
        0.28f
    );

    public static final WallDefinition METAL = new WallDefinition(
        "metal",
        '2',
        "textures/walls/C2METL03.png",
        0.36f,
        0.36f,
        0.34f
    );

    public static final WallDefinition MARBLE = new WallDefinition(
        "marble",
        '3',
        "textures/walls/C2MARB01.png",
        0.42f,
        0.55f,
        0.42f
    );

    public static final WallDefinition DOOR = new WallDefinition(
        "door",
        'D',
        "textures/walls/C2DOOR03.png",
        0.5f,
        0.46f,
        0.38f
    );

    public static final WallDefinition LIGHT_PANEL = new WallDefinition(
        "light_panel",
        '4',
        "textures/walls/C2LITE04.png",
        0.68f,
        0.58f,
        0.34f
    );

    public static final WallDefinition STORAGE_BOX = new WallDefinition(
        "storage_box",
        '5',
        "textures/walls/C2BOX01.png",
        0.42f,
        0.34f,
        0.22f
    );

    public static final WallDefinition DEMONIC_SKIN = new WallDefinition(
        "demonic_skin",
        '6',
        "textures/walls/C2SKIN01.png",
        0.54f,
        0.42f,
        0.34f
    );

    public static final WallDefinition SUPPORT = new WallDefinition(
        "support",
        '7',
        "textures/walls/C2MSUP03.png",
        0.34f,
        0.32f,
        0.28f
    );

    private static final Array<WallDefinition> ALL = new Array<>();

    static {
        ALL.add(BASIC_BRICK);
        ALL.add(BROWN_BRICK);
        ALL.add(METAL);
        ALL.add(MARBLE);
        ALL.add(DOOR);
        ALL.add(LIGHT_PANEL);
        ALL.add(STORAGE_BOX);
        ALL.add(DEMONIC_SKIN);
        ALL.add(SUPPORT);
    }

    private WallDefinitions() {
    }

    public static boolean isWallSymbol(char symbol) {
        return bySymbol(symbol) != null;
    }

    public static WallDefinition bySymbol(char symbol) {
        for (WallDefinition definition : ALL) {
            if (definition.getMapSymbol() == symbol) {
                return definition;
            }
        }
        return null;
    }

    public static WallDefinition defaultWall() {
        return BASIC_BRICK;
    }
}
