package net.kbd2.consolegame.gfx.sprite.provider;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.vec.TilePosition;
import net.kbd2.consolegame.util.RandUtil;

import java.util.List;

public class RandomSpriteProvider implements ISpriteProvider {
    private final char character;
    private final Colour colour;
    private final Sprite sprite;

    public RandomSpriteProvider(List<Character> options, List<Colour> colours) {
        this.character = RandUtil.list(options);
        this.colour = RandUtil.list(colours);
        this.sprite = new Sprite(this.character, this.colour);
    }

    @Override
    public Sprite getSprite(Level level, TilePosition pos) {
        return this.sprite;
    }
}
