package ru.alexberd.retrodungeon.entity;

public class ProjectileDefinitions {
    public static final ProjectileDefinition AGATHODEMON_FIREBALL = new ProjectileDefinition(
        "agathodemon_fireball",
        12,
        3.4f,
        0.18f,
        4.5f,
        7.5f,
        0.48f,
        0.48f,
        1f,
        0.32f,
        0.08f,
        new String[] {
            "textures/enemies/agathodemon/AGFBA0.png",
            "textures/enemies/agathodemon/AGFBB0.png",
            "textures/enemies/agathodemon/AGFBC0.png",
            "textures/enemies/agathodemon/AGFBD0.png",
            "textures/enemies/agathodemon/AGFBE0.png"
        },
        new String[] {
            "textures/enemies/agathodemon/AGFBF0.png",
            "textures/enemies/agathodemon/AGFBG0.png"
        }
    );

    private ProjectileDefinitions() {
    }
}
