package net.kbd2.consolegame.gfx.sprite.provider;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.Position;

public class SimpleSpriteProvider implements ISpriteProvider {
    private final Sprite sprite;

    public SimpleSpriteProvider(char character, Colour colour) {
        this.sprite = new Sprite(character, colour);
    }

    @Override
    public Sprite getSprite(Level level, Position pos) {
        return this.sprite;
    }
}
