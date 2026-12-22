package net.kbd2.consolegame.level.object.structure;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;
import net.kbd2.consolegame.level.object.TileObject;

public class Portal extends TileObject {
    public Portal() {
        super();
        this.sprites = new SimpleSpriteProvider(' ', Colour.WHITE);
    }

    @Override
    public boolean blocks() {
        return true;
    }
}
