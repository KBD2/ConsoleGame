package net.kbd2.consolegame.level.entity;

import net.kbd2.consolegame.util.vec.Position;
import net.kbd2.consolegame.util.vec.Vec2;

public class Entity {
    private Position position;

    private Vec2 velocity;

    public Entity() {
        this.position = new Position(0, 0);
    }

    public Position getPosition() {
        return this.position.copy();
    }

    public double getX() {
        return this.position.getX();
    }

    public double getY() {
        return this.position.getY();
    }

    public Vec2 getVelocity() {
        return this.velocity;
    }

    public void setVelocity(Vec2 velocity) {
        this.velocity = velocity;
    }

    public void move(Position newPosition) {
        this.position = newPosition.copy();
    }
}
