package net.kbd2.consolegame.level.generation;

import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.level.room.Room;
import net.kbd2.consolegame.level.room.RoomConfiguration;
import net.kbd2.consolegame.level.room.RoomSetManager;
import net.kbd2.consolegame.util.RandUtil;
import net.kbd2.consolegame.util.vec.Vec2i;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static net.kbd2.consolegame.ConsoleGame.debug;

public class LevelGenerator {
    private final int exponent;
    private QuadNode tree;
    private final RoomSetManager manager;

    public LevelGenerator(int exponent) {
        this.exponent = Math.clamp(exponent, 1, 4);
        this.manager = new RoomSetManager(new File("./data/dungeon.xml"));
        this.manager.loadRooms();
    }

    public QuadNode getTree() {
        return this.tree;
    }

    private List<QuadNode> getSubdividable(QuadNode node) {
        if (node.canSubdivide()) return List.of(node);
        QuadNode[] children = node.getChildren();
        if (children == null) return List.of();
        List<QuadNode> subdividable = new ArrayList<>();
        for (QuadNode child : children) {
            subdividable.addAll(getSubdividable(child));
        }
        return subdividable;
    }

    private int getMaxIterations(int exponent) {
        if (exponent == 0) return 0;
        return getMaxIterations(exponent - 1) * 4 + 1;
    }

    private List<Pair<QuadNode, Vec2i>> mapLeaves(QuadNode node, int x, int y) {
        if (!node.isSubdivided()) return List.of(Pair.of(node, new Vec2i(x, y)));
        List<Pair<QuadNode, Vec2i>> flattened = new ArrayList<>();
        QuadNode[] children = node.getChildren();
        for (int i = 0; i < 4; i++) {
            int cx = i % 2;
            int cy = i / 2;
            QuadNode child = children[i];
            flattened.addAll(mapLeaves(child, x + cx * (node.size / 2), y + cy * (node.size / 2)));
        }
        return flattened;
    }

    public RoomConfiguration getConfiguration(QuadNode node) {
        return this.manager.chooseConfiguration(node);
    }

    public Level generate() {
        debug("Generating level...");
        int sizeUnits = Math.powExact(2, exponent);
        Level level = new Level(sizeUnits, sizeUnits);

        debug("- Generating quadtree");
        this.tree = new QuadNode(sizeUnits);
        int maxIterations = getMaxIterations(this.exponent);
        int numIterations = Math.max(3, RandUtil.from(maxIterations / 3, 3 * maxIterations / 4));
        for (int i = 0; i < numIterations; i++) {
            List<QuadNode> nodes = getSubdividable(this.tree);
            QuadNode selected = RandUtil.list(nodes);
            selected.subdivide();
        }

        debug("- Creating rooms");
        for (Pair<QuadNode, Vec2i> pair : mapLeaves(this.tree, 0, 0)) {
            QuadNode node = pair.getLeft();
            if (node.size == 1 && RandUtil.uniform() < 0.35) continue;
            Vec2i position = pair.getRight();
            RoomConfiguration configuration = getConfiguration(node);
            Room room = new Room(node, position, configuration);
            level.addRoom(position, room);
        }

        debug("- Placing tiles");
        level.generateTiles();

        debug("Done.");
        return level;
    }
}
