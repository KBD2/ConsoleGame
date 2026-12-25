package net.kbd2.consolegame.level.room;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.level.generation.QuadNode;
import net.kbd2.consolegame.level.object.Air;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.ambient.Grass;
import net.kbd2.consolegame.level.object.structure.Wall;
import net.kbd2.consolegame.util.vec.TilePosition;
import net.kbd2.consolegame.util.RandUtil;

import java.util.*;

public class Room {
    public static int UNIT_WIDTH = 16;
    public static int UNIT_HEIGHT = 8;

    public final UUID id;

    public final int width;
    public final int height;

    private final QuadNode node;

    public final int x;
    public final int y;

    private final RoomConfiguration configuration;

    private final Map<TilePosition, Character> portalPatchUps = new HashMap<>();

    public Room(QuadNode node, TilePosition position, RoomConfiguration configuration) {
        this.id = UUID.randomUUID();

        this.node = node;
        this.configuration = configuration;

        this.width = configuration.getWidth();
        this.height = configuration.getHeight();

        TilePosition offset = getRandomOffset();

        this.x = position.getX() * UNIT_WIDTH + offset.getX();
        this.y = position.getY() * UNIT_HEIGHT + offset.getY();

        processPortals();
    }

    private TilePosition getRandomOffset() {
        int xRange = (this.node.size * UNIT_WIDTH) - this.width;
        int yRange = (this.node.size * UNIT_HEIGHT) - this.height;
        return new TilePosition(RandUtil.from(0, xRange), RandUtil.from(0, yRange));
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < this.width && y >= 0 && y < this.height;
    }

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y >= this.height) {
            throw new IndexOutOfBoundsException("Level access out of bounds!");
        }
    }

    private void processPortals() {
        for (int y = 0; y < this.height ; y++) {
            for (int x = 0; x < this.width; x++) {
                char point = this.configuration.getCharacter(x, y);
                if (point == 'P') {
                    int[][] deltas = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                    for (int[] delta : deltas) {
                        int tx = x + delta[0];
                        int ty = y + delta[1];
                        if (!inBounds(tx, ty)) continue;
                        char testPoint = this.configuration.getCharacter(tx, ty);
                        if (testPoint == 'W' || testPoint == 'L' || testPoint == 'U') {
                            this.portalPatchUps.put(new TilePosition(x, y), testPoint);
                            break;
                        }
                    }
                }
            }
        }
    }

    public TileObject getObject(int x, int y) {
        boundsCheck(x, y);
        char point = this.configuration.getCharacter(x, y);
        if (point == 'P') {
            point = this.portalPatchUps.getOrDefault(new TilePosition(x, y), '?');
        }
        if (point == 'W') return new Wall(Wall.Type.FULL);
        if (point == 'L') return new Wall(Wall.Type.LOWER);
        if (point == 'U') return new Wall(Wall.Type.UPPER);
        if (point == ' ' && RandUtil.uniform() < 0.1) return new Grass();

        return new Air();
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

    public int hashCode() {
        return this.id.hashCode();
    }

    public boolean equals(Object other) {
        if (other instanceof Room room) {
            return this.id.equals(room.id);
        }
        return false;
    }

    public TilePosition getCentre() {
        return new TilePosition(this.x + this.width / 2, this.y + this.height / 2);
    }

    public List<TilePosition> getPortals() {
        return new ArrayList<>(this.portalPatchUps.keySet());
    }
}
