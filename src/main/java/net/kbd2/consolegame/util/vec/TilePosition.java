package net.kbd2.consolegame.util.vec;

import net.kbd2.consolegame.level.tile.Tile;

import java.util.Objects;

public class TilePosition {
    private int x;
    private int y;

    public TilePosition copy() {
        return new TilePosition(this.x, this.y);
    }

    public TilePosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public boolean equals(Object other) {
        if (other instanceof TilePosition vec) {
            return this.x == vec.x && this.y == vec.y;
        }
        return false;
    }

    public TilePosition offset(TilePosition other) {
        this.x += other.x;
        this.y += other.y;
        return this;
    }

    public TilePosition offset(int x, int y) {
        this.x += x;
        this.y += y;
        return this;
    }

    public int distSquared(TilePosition other) {
        return Math.powExact(this.x - other.x, 2) + Math.powExact(this.y - other.y, 2);
    }

    public String toString() {
        return String.format("(%d, %d)", this.x, this.y);
    }
}
