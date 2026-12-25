package net.kbd2.consolegame.gfx;

import net.kbd2.consolegame.ConsoleGame;
import net.kbd2.consolegame.gfx.sprite.Sprite;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.level.generation.QuadNode;
import net.kbd2.consolegame.level.object.TileObject;
import net.kbd2.consolegame.level.room.Room;
import net.kbd2.consolegame.util.vec.TilePosition;
import net.kbd2.consolegame.util.Rect;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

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

    private final TerminalOutput output = new TerminalOutput();;
    private final RenderedChar[][] buffer = new RenderedChar[30][120];;
    private final List<String> logBuffer = new LinkedList<>();;
    private final List<String> debugLogBuffer = new LinkedList<>();

    private final Rect gameBorder = new Rect(0, 0, 59, 29);
    private final Rect gameWindow = new Rect(1, 1, 58, 28);

    private final Rect infoBorder = new Rect(59, 0, 119, 18);
    private final Rect infoWindow = new Rect(60, 1, 118, 17);

    private final Rect logBorder = new Rect(59, 18, 119, 29);
    private final Rect logWindow = new Rect(60, 19, 118, 28);

    private long lastMillis = 0;
    private int frameCounter = 0;
    private int lastFrameCount = 0;

    public boolean nodeDebug = false;

    public Renderer() {
        this.output.init();
    }

    private void boundsCheck(int x, int y) {
        if (x < 0 || x >= TerminalOutput.TERMINAL_WIDTH || y < 0 || y >= TerminalOutput.TERMINAL_HEIGHT) {
            throw new IndexOutOfBoundsException(String.format("Out of bounds: (%d, %d)", x, y));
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

    private void addToLog(List<String> buffer, String message, int maxLength) {
        while (!message.isEmpty()) {
            int cutoff = Math.min(message.length(), maxLength);
            String nextLine = message.substring(0, cutoff);
            buffer.addFirst(nextLine);
            message = message.substring(cutoff);
        }
    }

    public void log(String message) {
        addToLog(this.logBuffer, message, this.logWindow.width);
    }

    public void debugLog(String message) {
        addToLog(this.debugLogBuffer, message, TerminalOutput.TERMINAL_WIDTH);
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
        for (RenderedChar[] row : this.buffer) {
            Arrays.fill(row, null);
        }

        switch (ConsoleGame.mode) {
            case ConsoleGame.Mode.PLAY -> renderGameScreen(level);
            case ConsoleGame.Mode.DEBUG_LOGS -> renderDebugLogs();
        }

        this.output.output(this.buffer);
    }

    private void renderGameScreen(Level level) {
        drawBorder();

        TilePosition playerTilePos = level.getPlayer().getPosition().toTilePosition();

        TilePosition camPos = playerTilePos.copy().offset(-58 / 2, -28 / 2);
        for (int y = 0; y < this.gameWindow.height; y++) {
            for (int x = 0; x < this.gameWindow.width; x++) {
                int levelX = x + camPos.getX();
                int levelY = y + camPos.getY();
                if (levelX < 0 || levelX >= level.width || levelY < 0 || levelY >= level.height) {
                    continue;
                }
                TileObject object = level.getObject(levelX, levelY);
                if (object != null) {
                    drawSprite(this.gameWindow.x1 + x, this.gameWindow.y1 + y, object.getSprite(level, new TilePosition(levelX, levelY)));
                }
                if (this.nodeDebug) {
                    Room room = level.getRoom(levelX, levelY);
                    if (room != null) {
                        setBackground(this.gameWindow.x1 + x, this.gameWindow.y1 + y, room.getNodeDebugColour());
                    }
                }
            }
        }

        drawSprite(playerTilePos.getX() - camPos.getX() + this.gameWindow.x1, playerTilePos.getY() - camPos.getY() + this.gameWindow.y1, new Sprite('X', Colour.WHITE));

        drawString(this.infoWindow.x1, this.infoWindow.y1, String.format("%.2f, %.2f", level.getPlayer().getX(), level.getPlayer().getY()));
        TileObject object = level.getObject(level.getPlayer().getPosition().toTilePosition());
        if (object != null) {
            drawString(this.infoWindow.x1, this.infoWindow.y1 + 1, object.getSprite(level, playerTilePos).toString());
        }

        Room room = level.getRoom(playerTilePos.getX(), playerTilePos.getY());
        if (room != null) {
            drawString(this.infoWindow.x1, this.infoWindow.y1 + 2, room.getConfigId());
        }

        this.frameCounter++;
        if (System.currentTimeMillis() - this.lastMillis >= 1000) {
            drawString(this.infoWindow.x1, this.infoWindow.y1 + 3, Integer.toString(this.frameCounter));
            this.lastMillis = System.currentTimeMillis();
            this.lastFrameCount = frameCounter;
            this.frameCounter = 0;
        }
        drawString(this.infoWindow.x1, this.infoWindow.y1 + 3, Integer.toString(this.lastFrameCount));

        for (int i = 0; i < Math.min(LOG_NUM_LINES, this.logBuffer.size()); i++) {
            drawString(this.logWindow.x1, this.logWindow.y2 - i, this.logBuffer.get(i));
        }
    }

    private void renderDebugLogs() {
        for (int i = 0; i < Math.min(TerminalOutput.TERMINAL_HEIGHT, this.debugLogBuffer.size()); i++) {
            drawString(0, TerminalOutput.TERMINAL_HEIGHT - i - 1, this.debugLogBuffer.get(i));
        }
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
