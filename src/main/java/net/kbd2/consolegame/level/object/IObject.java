package net.kbd2.consolegame.level.object;

import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.Position;

public interface IObject {
    Sprite getSprite(Level level, Position pos);
    boolean blocks();
}
