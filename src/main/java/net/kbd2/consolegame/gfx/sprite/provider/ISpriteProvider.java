package net.kbd2.consolegame.gfx.sprite.provider;

import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.Position;

public interface ISpriteProvider {
    Sprite getSprite(Level level, Position pos);
}
