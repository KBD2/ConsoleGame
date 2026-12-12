package net.kbd2.consolegame.level.object.ambient;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.provider.RandomSpriteProvider;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.util.RandUtil;

import java.util.List;

public class Grass extends TileObject {
    private static final List<Colour> choices = List.of(
            new Colour(34), new Colour(82), new Colour(118),
            new Colour(40), new Colour(10), new Colour(46)
    );

    public Grass() {
        super();
        this.sprites = new RandomSpriteProvider(List.of('`', '\'', '\"'), choices);
    }

    @Override
    public boolean blocks() {
        return false;
    }
}
