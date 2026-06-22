package ru.alexberd.retrodungeon.world;

import com.badlogic.gdx.utils.Array;

public class FloorCeilingDefinitions {
    public static final FloorCeilingDefinition STONE = new FloorCeilingDefinition(
        "stone",
        "textures/walls/C2STNE07.png",
        "textures/walls/C2METL03.png",
        0.09f,
        0.085f,
        0.08f,
        0.04f,
        0.04f,
        0.065f
    );

    public static final FloorCeilingDefinition TECH = new FloorCeilingDefinition(
        "tech",
        "textures/walls/C2PLAT00.png",
        "textures/walls/C2TECH01.png",
        0.07f,
        0.075f,
        0.075f,
        0.035f,
        0.04f,
        0.05f
    );

    public static final FloorCeilingDefinition MARBLE = new FloorCeilingDefinition(
        "marble",
        "textures/walls/C2MARB00.png",
        "textures/walls/C2MARB90.png",
        0.07f,
        0.095f,
        0.07f,
        0.035f,
        0.045f,
        0.04f
    );

    private static final Array<FloorCeilingDefinition> ALL = new Array<>();

    static {
        ALL.add(STONE);
        ALL.add(TECH);
        ALL.add(MARBLE);
    }

    private FloorCeilingDefinitions() {
    }

    public static FloorCeilingDefinition byId(String id) {
        for (FloorCeilingDefinition definition : ALL) {
            if (definition.getId().equals(id)) {
                return definition;
            }
        }
        return null;
    }

    public static FloorCeilingDefinition defaultTheme() {
        return STONE;
    }
}
