package net.kbd2.consolegame.level.object.structure;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;
import net.kbd2.consolegame.level.object.TileObject;

public class Wall extends TileObject {
    public Wall() {
        super();
        this.sprites = new SimpleSpriteProvider('█', Colour.WHITE);
    }

    public boolean blocks() {
        return true;
    }
}
