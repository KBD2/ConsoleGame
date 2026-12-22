package net.kbd2.consolegame.level.object;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.gfx.sprite.provider.ISpriteProvider;
import net.kbd2.consolegame.gfx.sprite.provider.SimpleSpriteProvider;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.vec.Vec2i;

/***
 Represents a generic object in the level matrix.
 */
public abstract class TileObject implements IObject {
    private Position position;
    protected ISpriteProvider sprites;

    public TileObject() {
        this.position = new Position(0, 0);
        this.sprites = new SimpleSpriteProvider('�', Colour.WHITE);
    }

    public Vec2i getPosition() {
        return this.position.copy();
    }

    public void setPosition(Position position) {
        this.position = position.copy();
    }

    public Sprite getSprite(Level level, Position position) {
        return this.sprites.getSprite(level, position);
    }
}
