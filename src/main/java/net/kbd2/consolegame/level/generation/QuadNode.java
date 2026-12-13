package net.kbd2.consolegame.level.generation;

import net.kbd2.consolegame.gfx.Colour;
import net.kbd2.consolegame.util.RandUtil;

import java.util.Arrays;

public class QuadNode {
    public final int size;
    public final Colour debugColour;
    private QuadNode[] children;

    public QuadNode(int size) {
        this.size = size;
        this.debugColour = new Colour(RandUtil.from(0, 200));
        this.children = null;
    }

    public boolean isSubdivided() {
        return this.children != null;
    }

    public boolean canSubdivide() {
        return !isSubdivided() && (this.size % 2) == 0;
    }

    public QuadNode[] getChildren() {
        if (this.children == null) return null;
        return Arrays.copyOf(this.children, 4);
    }

    public void subdivide() {
        if (!canSubdivide()) {
            throw new RuntimeException(String.format("Quad node of size %d can't be subdivided!", this.size));
        }
        if (this.children != null) {
            throw new RuntimeException("Quad node is already subdivided!");
        }
        this.children = new QuadNode[4];
        for (int i = 0; i < 4; i++) {
            this.children[i] = new QuadNode(this.size / 2);
        }
    }
}
