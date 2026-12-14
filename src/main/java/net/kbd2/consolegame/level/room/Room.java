package net.kbd2.consolegame.level.room;

import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.ambient.Grass;
import net.kbd2.consolegame.level.object.structure.Wall;

public class Room {
    public static int UNIT_WIDTH = 32;
    public static int UNIT_HEIGHT = 16;

    public final int width;
    public final int height;

    public final int widthUnits;
    public final int heightUnits;

    public final int x;
    public final int y;

    public Room(int x, int y, int widthUnits, int heightUnits) {
        this.x = x;
        this.y = y;

        this.widthUnits = widthUnits;
        this.heightUnits = heightUnits;

        this.width = 20;
        this.height = 10;
    }

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= UNIT_WIDTH || y < 0 || y >= UNIT_HEIGHT) {
            throw new IndexOutOfBoundsException("Level access out of bounds!");
        }
    }

    public TileObject getObject(int rx, int ry) {
        boundsCheck(rx, ry);
        if (ry == 0) {
            return new Wall();
        }
        if (ry == this.height - 1) {
            return new Wall();
        }
        if (rx < 2) {
            return new Wall();
        }
        if (rx > this.width - 3) {
            return new Wall();
        }
        if (Math.random() < 0.1) {
            return new Grass();
        }
        return null;
    }
}
