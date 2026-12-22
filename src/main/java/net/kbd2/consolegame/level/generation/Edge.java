package net.kbd2.consolegame.level.generation;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record Edge(UUID a, UUID b, int dist) {
    public @NotNull String toString() {
        return String.format("(%s -> %s, %d)", this.a, this.b, this.dist);
    }
}
