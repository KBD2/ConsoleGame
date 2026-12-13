package net.kbd2.consolegame.gfx;

// TODO: Make this more robust when I know everything I'll need
public class RenderedChar {
    public char character;
    public Colour foreground;
    public Colour background;

    public RenderedChar(char character) {
        this(character, null, null);
    }

    public RenderedChar(char character, Colour foreground) {
        this(character, foreground, null);
    }

    public RenderedChar(char character, Colour foreground, Colour background) {
        this.character = character;
        this.foreground = foreground;
        this.background = background;
    }
}
