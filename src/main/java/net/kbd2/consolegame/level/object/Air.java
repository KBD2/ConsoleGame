package net.kbd2.consolegame.level.object;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;

public class Air extends TileObject {
    public Air() {
        this.sprites = new SimpleSpriteProvider(' ', Colour.WHITE);
    }

    @Override
    public boolean blocks() {
        return false;
    }
}
