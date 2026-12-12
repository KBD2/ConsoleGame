package net.kbd2.consolegame.level.tile;

import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.vec.Vec2i;

public class Tile {
    private final Position position;
    private TileObject object;

    public Tile(Position position) {
        this.position = position;
    }

    public Vec2i getPosition() {
        return this.position.copy();
    }

    public boolean hasObject() {
        return this.object != null;
    }

    public TileObject getObject() {
        return this.object;
    }

    public TileObject replaceObject(TileObject newObject) {
        TileObject prev = this.object;
        this.object = newObject;
        if (this.object != null) {
            this.object.setPosition(this.position.copy());
        }
        return prev;
    }
}
