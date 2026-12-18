package net.kbd2.consolegame.level.room;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.level.generation.QuadNode;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.ambient.Grass;
import net.kbd2.consolegame.level.object.structure.Wall;
import net.kbd2.consolegame.util.RandUtil;
import net.kbd2.consolegame.util.vec.Vec2i;

public class Room {
    public static int UNIT_WIDTH = 32;
    public static int UNIT_HEIGHT = 16;

    public final int width;
    public final int height;

    private final QuadNode node;

    public final int x;
    public final int y;

    private final RoomConfiguration configuration;

    public Room(QuadNode node, Vec2i position, RoomConfiguration configuration) {
        this.node = node;
        this.configuration = configuration;

        this.width = configuration.getWidth();
        this.height = configuration.getHeight();

        Vec2i offset = getRandomOffset();

        this.x = position.getX() * UNIT_WIDTH + offset.getX();
        this.y = position.getY() * UNIT_HEIGHT + offset.getY();
    }

    private Vec2i getRandomOffset() {
        int xRange = (this.node.size * UNIT_WIDTH) - this.width;
        int yRange = (this.node.size * UNIT_HEIGHT) - this.height;
        return new Vec2i(RandUtil.from(0, xRange), RandUtil.from(0, yRange));
    }

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y >= this.height) {
            throw new IndexOutOfBoundsException("Level access out of bounds!");
        }
    }

    public TileObject getObject(int rx, int ry) {
        boundsCheck(rx, ry);
        char point = this.configuration.getCharacter(rx, ry);
        if (point == 'W') return new Wall();
        if (point == ' ' && RandUtil.uniform() < 0.1) return new Grass();
        return null;
    }

    public int getWidthInUnits() {
        return this.node.size;
    }

    public int getHeightInUnits() {
        return this.node.size;
    }

    public Colour getNodeDebugColour() {
        return this.node.debugColour;
    }

    public String getConfigId() {
        return this.configuration.id;
    }
}
