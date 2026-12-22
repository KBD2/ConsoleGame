package net.kbd2.consolegame.util.vec;

public class Vec2i extends Vec2<Integer> {
    public Vec2i(int x, int y) {
        super(x, y);
    }

    public Vec2i copy() {
        return new Vec2i(this.x, this.y);
    }

    public Vec2i add(Vec2<? extends Number> other) {
        this.x += other.x.intValue();
        this.y += other.y.intValue();
        return this;
    }

    public Vec2i add(int x, int y) {
        this.x += x;
        this.y += y;
        return this;
    }

    public Vec2i sub(Vec2<? extends Number> other) {
        this.x -= other.x.intValue();
        this.y -= other.y.intValue();
        return this;
    }

    public Vec2i sub(int x, int y) {
        this.x -= x;
        this.y -= y;
        return this;
    }

    public int distSquared(Vec2<? extends Number> other) {
        return Math.powExact(this.x - other.x.intValue(), 2) + Math.powExact(this.y - other.y.intValue(), 2);
    }

    public String toString() {
        return String.format("(%d, %d)", this.x, this.y);
    }
}
