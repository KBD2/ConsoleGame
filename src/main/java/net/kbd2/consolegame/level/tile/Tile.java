package net.kbd2.consolegame.level.tile;

import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.util.vec.TilePosition;

public class Tile {
    private final TilePosition position;
    private TileObject object;

    public Tile(TilePosition position) {
        this.position = position;
    }

    public TilePosition getPosition() {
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
