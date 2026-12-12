package net.kbd2.consolegame.gfx;

import org.jetbrains.annotations.NotNull;

import java.security.InvalidParameterException;

public class Colour {
    public static final Colour WHITE = new Colour(255);

    public final int index;

    public Colour(int index) {
        if (index < 0 || index > 255) {
            throw new InvalidParameterException("Invalid colour!");
        }
        this.index = index;
    }

    @NotNull
    public String toString() {
        return String.format("(index %x)", this.index);
    }
}
