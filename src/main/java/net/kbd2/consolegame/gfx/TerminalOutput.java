package net.kbd2.consolegame.gfx;

public class TerminalOutput {
    private static final String HIDE_CURSOR = "\u001b[?25l";
    private static final String CLEAR_CONSOLE = "\u001b[2J";
    private static final String BEGIN_SYNC = "\u001b[?2026h";
    private static final String END_SYNC = "\u001b[?2026l";
    private static final String SCROLL_UP = "\u001b[1S";
    private static final String RESET = "\u001b[0m";

    public static final int TERMINAL_WIDTH = 120;
    public static final int TERMINAL_HEIGHT = 30;

    public TerminalOutput() {
    }

    public void init() {
        System.out.print(HIDE_CURSOR + CLEAR_CONSOLE);
    }

    public static void setWindowTitle(String title) {
        System.out.printf("\u001b]0;%s\u001b\\", title);
    }

    private static String cursorPosition(int x, int y) {
        return String.format("\u001b[%d;%dH", y, x);
    }

    public static void setScrollingRegion(int top, int bottom) {
        System.out.printf("\u001b[%d;%dr", top + 1, bottom + 1);
    }

    private static String fgColour(Colour colour) {
        return String.format("\u001b[38;5;%dm", colour.index);
    }
    private static String bgColour(Colour colour) {
        return String.format("\u001b[48;5;%dm", colour.index);
    }

    public void output(RenderedChar[][] buffer) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < buffer.length; i++) {
            RenderedChar[] strings = buffer[i];
            for (RenderedChar point : strings) {
                if (point != null) {
                    if (point.foreground != null) {
                        builder.append(fgColour(point.foreground));
                    }
                    if (point.background != null) {
                        builder.append(bgColour(point.background));
                    }
                    builder.append(point.character);
                    builder.append(RESET);
                } else {
                    builder.append(' ');
                }
            }
            if (i < buffer.length - 1) {
                builder.append('\n');
            }
        }
        System.out.print(BEGIN_SYNC);
        System.out.print(cursorPosition(1, 1));
        System.out.print(builder);
        System.out.print(END_SYNC);
    }
}
