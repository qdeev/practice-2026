package ru.alexberd.retrodungeon.world;

public enum Tile {
    FLOOR('.', false),
    WALL('#', true),
    EXIT('X', false);

    private final char symbol;
    private final boolean blocking;

    Tile(char symbol, boolean blocking) {
        this.symbol = symbol;
        this.blocking = blocking;
    }

    public char getSymbol() {
        return symbol;
    }

    public boolean isBlocking() {
        return blocking;
    }

    public static Tile fromSymbol(char symbol) {
        switch (symbol) {
            case '.':
            case 'P':
                return FLOOR;
            case '#':
                return WALL;
            case 'X':
                return EXIT;
            default:
                throw new IllegalArgumentException("Unknown level tile: '" + symbol + "'");
        }
    }
}
