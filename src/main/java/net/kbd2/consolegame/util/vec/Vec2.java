package net.kbd2.consolegame.util.vec;

public final class Vec2 {

    private double x;
    private double y;

    public Vec2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void add(Vec2 other) {
        this.x += other.x;
        this.y += other.y;
    }

    public void add(double x, double y) {
        this.x += x;
        this.y += y;
    }

    public void multiply(double scale) {
        this.x *= scale;
        this.y *= scale;
    }

    public void cap(double min, double max) {
        this.x = Math.clamp(this.x, min, max);
        this.y = Math.clamp(this.y, min, max);
    }

    @Override
    public String toString() {
        return "Vec2[" +
                "x=" + x + ", " +
                "y=" + y + ']';
    }
}
