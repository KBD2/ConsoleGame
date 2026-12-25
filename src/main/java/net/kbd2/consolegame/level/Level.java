package net.kbd2.consolegame.level;

import net.kbd2.consolegame.level.entity.Entity;
import net.kbd2.consolegame.level.entity.Player;
import net.kbd2.consolegame.level.generation.Edge;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.object.ambient.Pathway;
import net.kbd2.consolegame.level.room.Room;
import net.kbd2.consolegame.level.tile.Tile;
import net.kbd2.consolegame.util.vec.Position;
import net.kbd2.consolegame.util.vec.TilePosition;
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
                this.tiles[y][x] = new Tile(new TilePosition(x, y));
            }
        }

        this.roomGrid = new UUID[this.height][this.width];

        this.player = new Player();
        addEntity(this.player, new Position(this.width / 2, this.height / 2));
    }

    public void addRoom(TilePosition position, Room room) {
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

    public boolean inBounds(TilePosition pos) {
        return inBounds(pos.getX(), pos.getY());
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < this.width && y >= 0 && y < this.height;
    }

    public Tile getTile(TilePosition pos) {
        return getTile(pos.getX(), pos.getY());
    }

    public Tile getTile(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y > this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.tiles[y][x];
    }

    public Room getRoom(TilePosition pos) {
        return getRoom(pos.getX(), pos.getY());
    }

    public Room getRoom(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y > this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.rooms.get(this.roomGrid[y / Room.UNIT_HEIGHT][x / Room.UNIT_WIDTH]);
    }

    public TileObject getObject(TilePosition pos) {
        return getObject(pos.getX(), pos.getY());
    }

    public TileObject getObject(int x, int y) {
        if (x < 0 || x >= this.width || y < 0 || y >= this.height) {
            throw new IndexOutOfBoundsException("Tile index out of bounds!");
        }
        return this.tiles[y][x].getObject();
    }

    public boolean blocks(TilePosition pos, Entity entity) {
        return blocks(pos.getX(), pos.getY(), entity);
    }

    public boolean blocks(int x, int y, Entity entity) {
        //if (entity != null) return false;
        TileObject object = getObject(x, y);
        if (object != null) return object.blocks();
        return false;
    }

    public void generateTiles() {
        for (Room room : this.rooms.values()) {
            for (int rY = 0; rY < room.height; rY++) {
                for (int rX = 0; rX < room.width; rX++) {
                    getTile(room.x + rX, room.y + rY).replaceObject(room.getObject(rX, rY));
                }
            }
        }

        placePassages();

        /*for (int x = 0; x < this.width; x++) {
            this.tiles[0][x].replaceObject(new Wall());
            this.tiles[this.height - 1][x].replaceObject(new Wall());
        }
        for (int y = 0; y < this.height; y++) {
            this.tiles[y][0].replaceObject(new Wall());
            this.tiles[y][this.width - 1].replaceObject(new Wall());
        }*/
    }

    // A*
    static class PathNode {
        TilePosition head;
        TilePosition target;
        Set<TilePosition> path = new LinkedHashSet<>();
        int weight = -1;

        public PathNode(TilePosition start, TilePosition target) {
            this.head = start.copy();
            this.target = target.copy();
        }

        public int getWeight() {
            if (this.weight == -1) this.weight = this.path.size()
                    + Math.abs(this.head.getX() - target.getX())
                    + Math.abs(this.head.getY() - target.getY());
            return this.weight;
        }
    }

    private void placePassages() {
        for (Edge edge : this.passages) {
            Pair<TilePosition, TilePosition> portals = getBestPortals(edge);
            getTile(portals.getLeft()).replaceObject(null);
            getTile(portals.getRight()).replaceObject(null);
            Set<TilePosition> path = findPath(portals.getLeft(), portals.getRight());
            if (path != null) {
                for (TilePosition position : path) {
                    getTile(position).replaceObject(new Pathway());
                }
            }
        }
    }

    private Set<TilePosition> findPath(TilePosition start, TilePosition finish) {
        PriorityQueue<PathNode> queue = new PriorityQueue<>(Comparator.comparingInt(PathNode::getWeight));
        queue.add(new PathNode(start, finish));
        Map<TilePosition, PathNode> bestNodes = new HashMap<>();
        while (!queue.isEmpty()) {
            PathNode node = queue.poll();
            int[][] deltas = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] delta : deltas) {
                TilePosition testPos = node.head.copy().offset(delta[0], delta[1]);
                if (!inBounds(testPos)) continue;
                if (getObject(testPos) != null) continue;
                if (testPos.equals(node.target)) {
                    Set<TilePosition> path = new LinkedHashSet<>(node.path);
                    path.add(node.head);
                    path.add(testPos);
                    return path;
                }
                if (!blocks(testPos, null) && !node.path.contains(testPos)) {
                    PathNode testNode = new PathNode(testPos, node.target);
                    testNode.path.addAll(node.path);
                    testNode.path.add(node.head);
                    if (!bestNodes.containsKey(testPos) || bestNodes.get(testPos).getWeight() > testNode.getWeight()) {
                        bestNodes.put(testPos, testNode);
                    } else continue;
                    queue.add(testNode);
                }
            }
        }
        return null;
    }

    private Pair<TilePosition, TilePosition> getBestPortals(Edge edge) {
        Room a = this.rooms.get(edge.a());
        Room b = this.rooms.get(edge.b());
        Pair<TilePosition, TilePosition> bestPair = null;
        int shortest = Integer.MAX_VALUE;
        for (TilePosition portal : a.getPortals()) {
            portal = portal.copy().offset(a.x, a.y);
            for (TilePosition testPortal : b.getPortals()) {
                testPortal = testPortal.copy().offset(b.x, b.y);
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
