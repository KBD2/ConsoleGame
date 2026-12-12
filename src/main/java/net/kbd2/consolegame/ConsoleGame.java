package net.kbd2.consolegame;

import com.sun.jna.platform.win32.WinDef;
import net.kbd2.consolegame.gfx.Renderer;
import net.kbd2.consolegame.gfx.TerminalOutput;
import net.kbd2.consolegame.input.InputHandler;
import net.kbd2.consolegame.input.KeyCode;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.WinApi;
import net.kbd2.consolegame.util.vec.Vec2i;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConsoleGame {
    public static final String TITLE = "Console Game";
    public static final int WIDTH = 200;
    public static final int HEIGHT = 100;

    private static Renderer renderer;
    private static Level level;
    private static InputHandler input;

    private static final AtomicBoolean flag = new AtomicBoolean(false);

    private static int moveCooldown;

    static void main() throws InterruptedException {
        renderer = new Renderer();
        level = new Level(WIDTH, HEIGHT);
        level.generate();
        input = new InputHandler();
        TerminalOutput.setWindowTitle(TITLE);

        moveCooldown = 0;

        mainLoop();
    }

    private static void mainLoop() throws InterruptedException {
        ScheduledExecutorService gameLoopExecutor = Executors.newSingleThreadScheduledExecutor();
        gameLoopExecutor.scheduleAtFixedRate(
                ConsoleGame::interrupt,
                0,
                (long) (1_000_000.0/30.0),
                TimeUnit.MICROSECONDS
        );

        while (true) {
            Thread.sleep(0, 1_000);
            if (flag.get()) {
                flag.set(false);
                renderer.render(level);
                if (!update()) {
                    break;
                }
            }
        }

        gameLoopExecutor.close();
    }

    public static void interrupt() {
        flag.set(true);
    }

    static boolean flipFlop = false;
    private static boolean update() {
        if (moveCooldown > 0) {
            moveCooldown--;
            return true;
        }

        WinDef.HWND foreground = WinApi.getForegroundWindow();
        if (foreground == null || !Objects.equals(foreground.getPointer(), WinApi.findWindowW(TITLE).getPointer())) {
            return true;
        }

        Position newPos = level.getPlayerPos();
        if (input.keyDown(KeyCode.KEY_A) && level.getPlayerPos().getX() > 0) {
            newPos.sub(1, 0);
        }
        if (input.keyDown(KeyCode.KEY_D) && level.getPlayerPos().getX() < level.width - 1) {
            newPos.add(1, 0);
        }
        if (input.keyDown(KeyCode.KEY_W) && level.getPlayerPos().getY() > 0) {
            newPos.sub(0, 1);
        }
        if (input.keyDown(KeyCode.KEY_S) && level.getPlayerPos().getY() < level.height - 1) {
            newPos.add(0, 1);
        }

        if (input.keyDown(KeyCode.KEY_C)) {
            if (!flipFlop) {
                flipFlop = true;
                renderer.log("Test " + Math.random());
            }
        } else {
            flipFlop = false;
        }

        if (!level.blocks(newPos) && !newPos.equals(level.getPlayerPos())) {
            level.movePlayer(newPos);
            moveCooldown = 3;
        }
        return true;
    }

}
