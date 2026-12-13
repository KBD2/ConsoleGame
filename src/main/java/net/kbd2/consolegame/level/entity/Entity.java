package net.kbd2.consolegame.level.entity;

import net.kbd2.consolegame.util.Position;

public class Entity {
    private Position position;

    public Entity() {
        this.position = new Position(0, 0);
    }

    public Position getPosition() {
        return this.position.copy();
    }

    public int getX() {
        return this.position.getX();
    }

    public int getY() {
        return this.position.getY();
    }

    public void move(Position newPosition) {
        this.position = newPosition.copy();
    }
}
