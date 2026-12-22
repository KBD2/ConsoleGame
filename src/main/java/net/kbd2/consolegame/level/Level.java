package net.kbd2.consolegame.level;

import net.kbd2.consolegame.level.entity.Entity;
import net.kbd2.consolegame.level.entity.Player;
import net.kbd2.consolegame.level.generation.Edge;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.room.Room;
import net.kbd2.consolegame.level.tile.Tile;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.vec.Vec2i;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;

public class Level {
    public final int unitsX;
    public final int unitsY;
    public final int width;
    public final int height;

    private List<Entity> entities = new LinkedList<>();

    private final Player player;

    private final Tile[][] tiles;
    private final Map<UUID, Room> rooms = new HashMap<>();
    private final UUID[][] roomGrid;

    private List<Edge> passages;

    public Level(int unitsX, int unitsY) {
        this.unitsX = unitsX;
        this.unitsY = unitsY;
        this.width = this.unitsX * Room.UNIT_WIDTH;
        this.height = this.unitsY * Room.UNIT_HEIGHT;
        this.tiles = new Tile[this.height][this.width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                this.tiles[y][x] = new Tile(new Position(x, y));
            }
        }

        this.roomGrid = new UUID[this.height][this.width];

        this.player = new Player();
        addEntity(this.player, new Position(this.width / 2, this.height / 2));
    }

    public void addRoom(Vec2i position, Room room) {
        this.rooms.put(room.id, room);
        for (int uy = 0; uy < room.getHeightInUnits(); uy++) {
            for (int ux = 0; ux < room.getWidthInUnits(); ux++) {
                this.roomGrid[position.getY() + uy][position.getX() + ux] = room.id;
            }
        }
    }

    public Room getRoom(UUID id) {
        return this.rooms.get(id);
    }

    public Player getPlayer() {
        return this.player;
    }

    public boolean inBounds(Position pos) {
        return inBounds(pos.getX(), pos.getY());
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < this.width && y >= 0 && y < this.height;
    }

    public Tile getTile(Position pos) {
        return getTile(pos.getX(), pos.getY());
    }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y > this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.tiles[y][x];
    }

    public Room getRoom(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y > this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.rooms.get(this.roomGrid[y / Room.UNIT_HEIGHT][x / Room.UNIT_WIDTH]);
    }

    public TileObject getObject(Vec2i pos) {
        return getObject(pos.getX(), pos.getY());
    }

    public TileObject getObject(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y >= this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.tiles[y][x].getObject();
    }

    public boolean blocks(Vec2i pos) {
        return blocks(pos.getX(), pos.getY());
    }

    public boolean blocks(int x, int y) {
        if (true) return false;
        TileObject object = getObject(x, y);
        if (object != null) return object.blocks();
        return false;
    }

    public void generateTiles() {
        for (Room room : this.rooms.values()) {
            for (int rY = 0; rY < room.height; rY++) {
                for (int rX = 0; rX < room.width; rX++) {
                    this.tiles[room.y + rY][room.x + rX].replaceObject(room.getObject(rX, rY));
                }
            }
        }

        for (Edge edge : this.passages) {
            Pair<Vec2i, Vec2i> portals = getBestPortals(edge);
            this.tiles[portals.getLeft().getY()][portals.getLeft().getX()].replaceObject(null);
            this.tiles[portals.getRight().getY()][portals.getRight().getX()].replaceObject(null);
        }

        /*for (int x = 0; x < this.width; x++) {
            this.tiles[0][x].replaceObject(new Wall());
            this.tiles[this.height - 1][x].replaceObject(new Wall());
        }
        for (int y = 0; y < this.height; y++) {
            this.tiles[y][0].replaceObject(new Wall());
            this.tiles[y][this.width - 1].replaceObject(new Wall());
        }*/
    }

    private Pair<Vec2i, Vec2i> getBestPortals(Edge edge) {
        Room a = this.rooms.get(edge.a());
        Room b = this.rooms.get(edge.b());
        Pair<Vec2i, Vec2i> bestPair = null;
        int shortest = Integer.MAX_VALUE;
        for (Vec2i portal : a.getPortals()) {
            portal = portal.copy().add(a.x, a.y);
            for (Vec2i testPortal : b.getPortals()) {
                testPortal = testPortal.copy().add(new Vec2i(b.x, b.y));
                int dist = portal.distSquared(testPortal);
                if (dist < shortest) {
                    shortest = dist;
                    bestPair = Pair.of(portal, testPortal);
                }
            }
        }
        return bestPair;
    }

    public void moveEntity(Entity entity, Position newPos) {
        entity.move(newPos);
    }

    public Entity addEntity(Entity entity, Position position) {
        entity.move(position);
        this.entities.add(entity);
        return entity;
    }

    public List<Room> getRooms() {
        return new ArrayList<>(this.rooms.values());
    }

    public void setPassages(List<Edge> passages) {
        this.passages = passages;
    }
}
