package net.kbd2.consolegame.util;

public class Rect {
    public final int x1, y1, x2, y2;
    public final int width, height;
    public Rect(int x1, int y1, int x2, int y2) {
        if (x2 < x1) {
            int temp = x1;
            x1 = x2;
            x2 = temp;
        }
        if (y2 < y1) {
            int temp = y1;
            y1 = y2;
            y2 = temp;
        }

        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.width = x2 - x1 + 1;
        this.height = y2 - y1 + 1;
    }
}
