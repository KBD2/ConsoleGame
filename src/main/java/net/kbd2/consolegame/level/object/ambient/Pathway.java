package net.kbd2.consolegame.level.object.ambient;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;
import net.kbd2.consolegame.level.object.TileObject;

public class Pathway extends TileObject {
    public Pathway() {
        super();
        this.sprites = new SimpleSpriteProvider('X', Colour.WHITE);
    }

    @Override
    public boolean blocks() {
        return false;
    }
}
