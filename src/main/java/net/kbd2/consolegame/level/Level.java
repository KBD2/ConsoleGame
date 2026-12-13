package net.kbd2.consolegame.level;

import net.kbd2.consolegame.level.entity.Entity;
import net.kbd2.consolegame.level.entity.Player;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.structure.Wall;
import net.kbd2.consolegame.level.room.Room;
import net.kbd2.consolegame.level.tile.Tile;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.vec.Vec2i;

import java.util.LinkedList;
import java.util.List;

public class Level {
    public final int roomsX;
    public final int roomsY;
    public final int width;
    public final int height;

    private List<Entity> entities;

    private final Player player;

    private final Tile[][] tiles;
    private final Room[][] rooms;

    public Level(int roomsX, int roomsY) {
        this.roomsX = roomsX;
        this.roomsY = roomsY;
        this.width = this.roomsX * Room.WIDTH;
        this.height = this.roomsY * Room.HEIGHT;
        this.tiles = new Tile[this.height][this.width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                this.tiles[y][x] = new Tile(new Position(x, y));
            }
        }
        this.rooms = new Room[this.height][this.width];
        for (int y = 0; y < this.roomsY; y++) {
            for (int x = 0; x < this.roomsX; x++) {
                this.rooms[y][x] = new Room();
            }
        }

        this.entities = new LinkedList<>();

        this.player = new Player();
        addEntity(this.player, new Position(50, 50));
    }

    public Player getPlayer() {
        return this.player;
    }

    public Tile getTile(Vec2i pos) {
        return getTile(pos.getX(), pos.getY());
    }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y > this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.tiles[y][x];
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
        TileObject object = getObject(x, y);
        if (object != null) return object.blocks();
        return false;
    }

    public void generate() {
        for (int y = 0; y < this.roomsY; y++) {
            for (int x = 0; x < this.roomsX; x++) {
                Room room = this.rooms[y][x];
                int levelX = x * Room.WIDTH;
                int levelY = y * Room.HEIGHT;
                for (int rY = 0; rY < Room.HEIGHT; rY++) {
                    for (int rX = 0; rX < Room.WIDTH; rX++) {
                        this.tiles[levelY + rY][levelX + rX].replaceObject(room.getObject(rX, rY));
                    }
                }
            }
        }
        for (int x = 0; x < this.width; x++) {
            this.tiles[0][x].replaceObject(new Wall());
            this.tiles[this.height - 1][x].replaceObject(new Wall());
        }
        for (int y = 0; y < this.height; y++) {
            this.tiles[y][0].replaceObject(new Wall());
            this.tiles[y][this.width - 1].replaceObject(new Wall());
        }
    }

    public void moveEntity(Entity entity, Position newPos) {
        entity.move(newPos);
    }

    public Entity addEntity(Entity entity, Position position) {
        entity.move(position);
        this.entities.add(entity);
        return entity;
    }
}
