package ru.alexberd.retrodungeon.ui;

public enum DoomFaceExpression {
    EVIL_GRIN(0),
    RAMPAGE(1),
    OUCH(2),
    IDLE_0(3),
    IDLE_1(4),
    IDLE_2(5),
    TURN_LEFT(6),
    TURN_RIGHT(7);

    private final int column;

    DoomFaceExpression(int column) {
        this.column = column;
    }

    public int getColumn() {
        return column;
    }
}
