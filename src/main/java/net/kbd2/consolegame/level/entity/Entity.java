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

    public void move(Position newPosition) {
        this.position = newPosition.copy();
    }
}
