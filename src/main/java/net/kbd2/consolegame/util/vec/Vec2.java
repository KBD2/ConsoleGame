package net.kbd2.consolegame.util.vec;

import java.util.Objects;

public class Vec2<T extends Number> {
    protected T x;
    protected T y;

    public Vec2<T> copy() {
        return new Vec2<>(this.x, this.y);
    }

    public Vec2(T x, T y) {
        this.x = x;
        this.y = y;
    }

    public T getX() {
        return x;
    }

    public void setX(T x) {
        this.x = x;
    }

    public T getY() {
        return y;
    }

    public void setY(T y) {
        this.y = y;
    }

    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public boolean equals(Object other) {
        if (other instanceof Vec2<?> vec) {
            return this.x == vec.x && this.y == vec.y;
        }
        return false;
    }
}
