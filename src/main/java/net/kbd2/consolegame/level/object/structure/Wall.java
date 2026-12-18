package net.kbd2.consolegame.level.object.structure;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.RandomSpriteProvider;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.util.RandUtil;

import java.util.List;

public class Wall extends TileObject {
    public Wall() {
        super();
        this.sprites = new SimpleSpriteProvider('█',
                RandUtil.uniform() < 0.1 ? new Colour(250): new Colour(249)
        );
    }

    public boolean blocks() {
        return true;
    }
}
