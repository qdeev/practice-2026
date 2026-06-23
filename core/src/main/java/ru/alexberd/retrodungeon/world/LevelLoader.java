package ru.alexberd.retrodungeon.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.GdxRuntimeException;
import ru.alexberd.retrodungeon.entity.EnemyDefinition;
import ru.alexberd.retrodungeon.entity.EnemyDefinitions;
import ru.alexberd.retrodungeon.entity.EnemySpawn;
import ru.alexberd.retrodungeon.entity.PickupDefinition;
import ru.alexberd.retrodungeon.entity.PickupDefinitions;
import ru.alexberd.retrodungeon.entity.PickupSpawn;

/**
 * Загружает текстовый уровень из assets и преобразует символы карты в игровые данные.
 *
 * <p>Loader отвечает за валидацию прямоугольной карты, создание стен, спавнов врагов,
 * предметов, точки старта игрока и точек выхода.</p>
 */
public class LevelLoader {
    public Level load(String path) {
        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) {
            throw new GdxRuntimeException("Level file not found: " + path);
        }

        String[] rawLines = file.readString("UTF-8").replace("\r", "").split("\n");
        Array<String> mapLines = new Array<>();
        FloorCeilingDefinition floorCeilingDefinition = FloorCeilingDefinitions.defaultTheme();
        boolean mapStarted = false;

        for (String rawLine : rawLines) {
            if (!mapStarted && rawLine.trim().isEmpty()) {
                continue;
            }
            if (!mapStarted && isMetadataLine(rawLine)) {
                floorCeilingDefinition = readMetadata(rawLine, floorCeilingDefinition);
                continue;
            }
            mapStarted = true;
            mapLines.add(rawLine);
        }

        if (mapLines.size == 0 || mapLines.get(0).isEmpty()) {
            throw new GdxRuntimeException("Level file is empty: " + path);
        }

        int width = mapLines.get(0).length();
        int height = mapLines.size;
        Tile[][] tiles = new Tile[height][width];
        WallDefinition[][] wallDefinitions = new WallDefinition[height][width];
        Vector2 playerStart = null;
        Array<EnemySpawn> enemySpawns = new Array<>();
        Array<PickupSpawn> pickupSpawns = new Array<>();
        Array<Vector2> exits = new Array<>();

        for (int y = 0; y < height; y++) {
            String line = mapLines.get(y);
            if (line.length() != width) {
                throw new GdxRuntimeException("Level must be rectangular. Line " + (y + 1)
                    + " has width " + line.length() + ", expected " + width + ".");
            }

            for (int x = 0; x < width; x++) {
                char symbol = line.charAt(x);
                if (WallDefinitions.isWallSymbol(symbol)) {
                    tiles[y][x] = Tile.WALL;
                    wallDefinitions[y][x] = WallDefinitions.bySymbol(symbol);
                } else if (EnemyDefinitions.isEnemySymbol(symbol)) {
                    EnemyDefinition definition = EnemyDefinitions.bySymbol(symbol);
                    tiles[y][x] = Tile.FLOOR;
                    enemySpawns.add(new EnemySpawn(definition, x + 0.5f, y + 0.5f));
                } else if (PickupDefinitions.isPickupSymbol(symbol)) {
                    PickupDefinition definition = PickupDefinitions.bySymbol(symbol);
                    tiles[y][x] = Tile.FLOOR;
                    pickupSpawns.add(new PickupSpawn(definition, x + 0.5f, y + 0.5f));
                } else {
                    try {
                        tiles[y][x] = Tile.fromSymbol(symbol);
                    } catch (IllegalArgumentException exception) {
                        throw new GdxRuntimeException("Invalid tile at " + x + "," + y + ": " + symbol, exception);
                    }
                }

                if (symbol == 'P') {
                    if (playerStart != null) {
                        throw new GdxRuntimeException("Level has more than one player start.");
                    }
                    playerStart = new Vector2(x + 0.5f, y + 0.5f);
                } else if (symbol == 'X') {
                    exits.add(new Vector2(x + 0.5f, y + 0.5f));
                }
            }
        }

        if (playerStart == null) {
            throw new GdxRuntimeException("Level has no player start tile: P");
        }

        if (tiles[(int) playerStart.y][(int) playerStart.x].isBlocking()) {
            throw new GdxRuntimeException("Player start is inside a blocking tile.");
        }

        return new Level(width, height, tiles, wallDefinitions, floorCeilingDefinition, playerStart, enemySpawns,
            pickupSpawns, exits);
    }

    private boolean isMetadataLine(String line) {
        return line.contains("=") && !line.startsWith("#");
    }

    private FloorCeilingDefinition readMetadata(String line, FloorCeilingDefinition currentTheme) {
        String[] parts = line.split("=", 2);
        String key = parts[0].trim();
        String value = parts[1].trim();
        if (!key.equals("theme") && !key.equals("floorCeilingTheme")) {
            return currentTheme;
        }

        FloorCeilingDefinition definition = FloorCeilingDefinitions.byId(value);
        if (definition == null) {
            throw new GdxRuntimeException("Unknown floor/ceiling theme: " + value);
        }
        return definition;
    }
}
