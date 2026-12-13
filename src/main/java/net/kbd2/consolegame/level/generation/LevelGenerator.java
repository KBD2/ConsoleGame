package net.kbd2.consolegame.level.generation;

import net.kbd2.consolegame.util.RandUtil;

import java.util.ArrayList;
import java.util.List;

public class LevelGenerator {
    private final int exponent;
    private QuadNode tree;

    public LevelGenerator(int exponent) {
        this.exponent = Math.clamp(exponent, 1, 4);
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

    public void generate() {
        this.tree = new QuadNode(Math.powExact(2, exponent));
        int maxIterations = getMaxIterations(this.exponent);
        int numIterations = Math.max(1, RandUtil.from(maxIterations / 3, maxIterations / 2));
        for (int i = 0; i < numIterations; i++) {
            List<QuadNode> nodes = getSubdividable(this.tree);
            QuadNode selected = RandUtil.list(nodes);
            selected.subdivide();
        }
    }
}
