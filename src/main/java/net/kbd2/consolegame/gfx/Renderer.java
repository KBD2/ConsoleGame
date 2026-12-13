package net.kbd2.consolegame.gfx;

import com.sun.jna.IntegerType;
import com.sun.jna.platform.win32.WinDef;
import net.kbd2.consolegame.ConsoleGame;
import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.level.generation.QuadNode;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.util.RandUtil;
import net.kbd2.consolegame.util.Rect;
import net.kbd2.consolegame.util.WinApi;
import net.kbd2.consolegame.util.vec.Vec2i;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static net.kbd2.consolegame.gfx.TerminalOutput.TERMINAL_HEIGHT;
import static net.kbd2.consolegame.gfx.TerminalOutput.TERMINAL_WIDTH;

public class Renderer {
    public static final char BORDER_VERT = '║';
    public static final char BORDER_HORIZ = '═';
    public static final char BORDER_UR = '╚';
    public static final char BORDER_UL = '╝';
    public static final char BORDER_DR = '╔';
    public static final char BORDER_DL = '╗';
    public static final char BORDER_UDR = '╠';
    public static final char BORDER_UDL = '╣';
    public static final char BORDER_LRD = '╦';
    public static final char BORDER_LRU = '╩';

    public static final int LOG_NUM_LINES = 10;

    private final TerminalOutput output;
    private final RenderedChar[][] buffer;
    private final List<String> logBuffer;

    private final Rect gameBorder;
    private final Rect gameWindow;

    private final Rect infoBorder;
    private final Rect infoWindow;

    private final Rect logBorder;
    private final Rect logWindow;

    private long nanos = -1;

    public Renderer() {
        this.buffer = new RenderedChar[30][120];
        this.output = new TerminalOutput();
        this.output.init();
        this.logBuffer = new LinkedList<>();

        this.gameBorder = new Rect(0, 0, 59, 29);
        this.gameWindow = new Rect(1, 1, 58, 28);

        this.infoBorder = new Rect(59, 0, 119, 18);
        this.infoWindow = new Rect(60, 1, 118, 17);

        this.logBorder = new Rect(59, 18, 119, 29);
        this.logWindow = new Rect(60, 19, 118, 28);
    }

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= ConsoleGame.WIDTH || y < 0 || y >= ConsoleGame.HEIGHT) {
            throw new IndexOutOfBoundsException();
        }
    }

    private void drawSprite(int x, int y, Sprite sprite) {
        boundsCheck(x, y);
        if (this.buffer[y][x] == null) {
            this.buffer[y][x] = new RenderedChar(sprite.character(), sprite.colour());
        } else {
            this.buffer[y][x].character = sprite.character();
            this.buffer[y][x].foreground = sprite.colour();
        }
    }

    private void drawChar(int x, int y, char character) {
        boundsCheck(x, y);
        if (this.buffer[y][x] == null) {
            this.buffer[y][x] = new RenderedChar(character, Colour.WHITE);
        } else {
            this.buffer[y][x].character = character;
        }
    }

    private void setBackground(int x, int y, Colour colour) {
        boundsCheck(x, y);
        if (this.buffer[y][x] == null) {
            this.buffer[y][x] = new RenderedChar(' ', Colour.WHITE, colour);
        } else {
            this.buffer[y][x].background = colour;
        }
    }

    private void drawString(int x, int y, String string) {
        for (int i = 0; i < string.length(); i++) {
            drawSprite(x + i, y, new Sprite(string.charAt(i), Colour.WHITE));
        }
    }

    private void drawHorizLine(int x, int y, int width, char character) {
        for (int dx = 0; dx < width; dx++) {
            drawChar(x + dx, y, character);
        }
    }

    private void drawVertLine(int x, int y, int height, char character) {
        for (int dy = 0; dy < height; dy++) {
            drawChar(x, y + dy, character);
        }
    }

    public void log(String message) {
        int maxLineLength = this.logWindow.width;
        while (!message.isEmpty()) {
            int cutoff = Math.min(message.length(), maxLineLength);
            String nextLine = message.substring(0, cutoff);
            this.logBuffer.addFirst(nextLine);
            message = message.substring(cutoff);
        }
    }

    private void drawBorder() {
        drawHorizLine(0, 0, 120, BORDER_HORIZ);
        drawHorizLine(0, 29, 120, BORDER_HORIZ);
        drawVertLine(0, 0, 30, BORDER_VERT);
        drawVertLine(119, 0, 30, BORDER_VERT);
        drawHorizLine(this.infoBorder.x1, this.infoBorder.y2, this.infoBorder.width, BORDER_HORIZ);
        drawVertLine(this.infoBorder.x1, 0, 30, BORDER_VERT);
        drawChar(this.gameBorder.x1, this.gameBorder.y1, BORDER_DR);
        drawChar(this.infoBorder.x2, this.infoBorder.y1, BORDER_DL);
        drawChar(this.gameBorder.x1, this.gameBorder.y2, BORDER_UR);
        drawChar(this.logBorder.x2, this.logBorder.y2, BORDER_UL);
        drawChar(this.gameBorder.x2, this.gameBorder.y1, BORDER_LRD);
        drawChar(this.gameBorder.x2, this.gameBorder.y2, BORDER_LRU);
        drawChar(this.infoBorder.x1, this.infoBorder.y2, BORDER_UDR);
        drawChar(this.infoBorder.x2, this.infoBorder.y2, BORDER_UDL);
    }

    public void render(Level level) {
        long newNanos = System.nanoTime();

        for (RenderedChar[] row : this.buffer) {
            Arrays.fill(row, null);
        }

        drawBorder();

        Vec2i player = level.getPlayer().getPosition();

        Vec2i camPos = player.copy().sub(58 / 2, 28 / 2);
        for (int y = 0; y < this.gameWindow.height; y++) {
            for (int x = 0; x < this.gameWindow.width; x++) {
                int levelX = x + camPos.getX();
                int levelY = y + camPos.getY();
                if (levelX < 0 || levelX >= level.width || levelY < 0 || levelY >= level.height) {
                    continue;
                }
                TileObject object = level.getObject(levelX, levelY);
                if (object != null) {
                    drawSprite(this.gameWindow.x1 + x, this.gameWindow.y1 + y, object.getSprite());
                }
            }
        }

        drawSprite(player.getX() - camPos.getX() + this.gameWindow.x1, player.getY() - camPos.getY() + this.gameWindow.y1, new Sprite('X', Colour.WHITE));

        drawString(this.infoWindow.x1, this.infoWindow.y1, String.format("%d, %d", level.getPlayer().getX(), level.getPlayer().getY()));
        TileObject object = level.getObject(level.getPlayer().getX(), level.getPlayer().getY());
        if (object != null) {
            drawString(this.infoWindow.x1, this.infoWindow.y1 + 1, object.getSprite().toString());
        }

        for (int i = 0; i < Math.min(LOG_NUM_LINES, this.logBuffer.size()); i++) {
            drawString(this.logWindow.x1, this.logWindow.y2 - i, this.logBuffer.get(i));
        }

        if (this.nanos > -1) {
            long delta = newNanos - this.nanos;
            double millis = ((double) delta) / 1_000_000;
            drawString(this.infoWindow.x1, this.infoWindow.y1 + 2, String.format("%.3f %.1f", millis, 1000.0d / millis));
        }
        this.nanos = newNanos;

        this.output.output(buffer);
    }

    private void renderNode(QuadNode node, int x, int y) {
        if (!node.isSubdivided()) {
            drawString(x, y, Integer.toString(node.size));
            for (int dy = 0; dy < node.size; dy++) {
                for (int dx = 0; dx < 2 * (node.size); dx++) {
                    setBackground(x + dx, y + dy, node.debugColour);
                }
            }
            return;
        }
        QuadNode[] children = node.getChildren();
        for (int i = 0; i < 4; i++) {
            int cx = i % 2;
            int cy = i / 2;
            QuadNode child = children[i];
            renderNode(child, x + cx * node.size, y + cy * (node.size / 2));
        }
    }

    public void renderQuadTree(QuadNode tree) {
        for (RenderedChar[] row : this.buffer) {
            Arrays.fill(row, null);
        }
        renderNode(tree, 0, 0);
        this.output.output(buffer);
    }
}
