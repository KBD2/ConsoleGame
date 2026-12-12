package net.kbd2.consolegame.level.room;

import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.ambient.Grass;
import net.kbd2.consolegame.level.object.structure.Wall;

public class Room {
    public static int WIDTH = 40;
    public static int HEIGHT = 20;

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new IndexOutOfBoundsException("Level access out of bounds!");
        }
    }

    public TileObject getObject(int x, int y) {
        boundsCheck(x, y);
        if (y == 0 && (x < 18 || x > 21)) {
            return new Wall();
        }
        if (y == HEIGHT - 1 && (x < 18 || x > 21)) {
            return new Wall();
        }
        if (x < 2 && (y < 9 || y > 10)) {
            return new Wall();
        }
        if (x > WIDTH - 3 && (y < 9 || y > 10)) {
            return new Wall();
        }
        if (Math.random() < 0.1) {
            return new Grass();
        }
        return null;
    }
}
