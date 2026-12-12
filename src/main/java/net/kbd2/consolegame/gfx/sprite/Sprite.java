package net.kbd2.consolegame.gfx.sprite;

import net.kbd2.consolegame.gfx.Colour;
import org.jetbrains.annotations.NotNull;

public record Sprite(char character, Colour colour) {
    public @NotNull String toString() {
        return String.format("{Char: %c, Col: %s}", character, colour.toString());
    }
}
