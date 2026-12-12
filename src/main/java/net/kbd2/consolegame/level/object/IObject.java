package net.kbd2.consolegame.level.object;

import net.kbd2.consolegame.gfx.sprite.Sprite;

public interface IObject {
    Sprite getSprite();
    boolean blocks();
}
