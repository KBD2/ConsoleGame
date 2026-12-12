package net.kbd2.consolegame.util;

import net.kbd2.consolegame.util.vec.Vec2i;

import java.util.Objects;

public class Position extends Vec2i {
    public Position(int x, int y) {
        super(x, y);
    }

    public Position copy() {
        return new Position(this.x, this.y);
    }

    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public boolean equals(Object other) {
        if (other instanceof Position position) {
            return Objects.equals(this.x, position.x) && Objects.equals(this.y, position.y);
        }
        return false;
    }
}
