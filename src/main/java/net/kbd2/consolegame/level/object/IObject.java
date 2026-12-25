package net.kbd2.consolegame.level.object;

import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.vec.TilePosition;

public interface IObject {
    Sprite getSprite(Level level, TilePosition pos);
    boolean blocks();
}
