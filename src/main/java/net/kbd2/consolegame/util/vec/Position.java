package net.kbd2.consolegame.util.vec;

import java.util.Objects;

public class Position {
    private double x;
    private double y;

    public Position copy() {
        return new Position(this.x, this.y);
    }

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public TilePosition toTilePosition() {
        return new TilePosition((int) this.x, (int) this.y);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public boolean equals(Object other) {
        if (other instanceof Position vec) {
            return this.x == vec.x && this.y == vec.y;
        }
        return false;
    }

    public Position offset(Position other) {
        this.x += other.x;
        this.y += other.y;
        return this;
    }

    public Position offset(double x, double y) {
        this.x += x;
        this.y += y;
        return this;
    }

    public Position offset(int x, int y) {
        this.x += x;
        this.y += y;
        return this;
    }

    public double dist(Position other) {
        return Math.sqrt(distSquared(other));
    }

    public double distSquared(Position other) {
        return Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2);
    }

    public String toString() {
        return String.format("(%f, %f)", this.x, this.y);
    }
}
