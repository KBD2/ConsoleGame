package net.kbd2.consolegame;

import net.kbd2.consolegame.gfx.Renderer;
import net.kbd2.consolegame.gfx.TerminalOutput;
import net.kbd2.consolegame.input.InputHandler;
import net.kbd2.consolegame.input.KeyCode;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.level.entity.Player;
import net.kbd2.consolegame.level.generation.LevelGenerator;
import net.kbd2.consolegame.util.WinApi;
import net.kbd2.consolegame.util.vec.Position;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConsoleGame {
    public static final String TITLE = "Console Game";
    public static final int FRAMERATE = 60;

    private static Renderer renderer;
    private static Level level;
    private static InputHandler input;

    private static LevelGenerator generator;

    private static final AtomicBoolean flag = new AtomicBoolean(false);

    private static int moveCooldown;

    public static Mode mode = Mode.PLAY;

    public enum Mode {
        PLAY,
        DEBUG_LOGS
    }

    private static final DateFormat format = new SimpleDateFormat("hh:mm:ss");
    public static void debug(String message) {
        renderer.debugLog(format.format(new Date()) + " " + message);
    }

    static void main() throws InterruptedException {
        renderer = new Renderer();

        generator = new LevelGenerator(5);

        level = generator.generate();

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
                (long) (1_000_000.0 / FRAMERATE),
                TimeUnit.MICROSECONDS
        );

        while (true) {
            Thread.sleep(0, 10_000);
            if (flag.compareAndSet(true, false)) {
                try {
                    renderer.render(level);
                    if (!update()) {
                        break;
                    }
                } catch (Exception e) {
                    debug(e.getMessage() + " " + Arrays.toString(e.getStackTrace()));
                    mode = Mode.DEBUG_LOGS;
                }
            }
        }

        gameLoopExecutor.close();
    }

    public static void interrupt() {
        flag.set(true);
    }

    private static boolean update() {
        input.tick();

        if (!WinApi.isTerminalFocused()) {
            return true;
        }

        if (input.keyDown(KeyCode.KEY_ESC)) {
            return false;
        }

        if (input.keyPressed(KeyCode.KEY_G)) {
            level = generator.generate();
        }

        if (input.keyPressed(KeyCode.KEY_X)) {
            mode = switch(mode) {
                case PLAY -> Mode.DEBUG_LOGS;
                case DEBUG_LOGS -> Mode.PLAY;
            };
        }

        if (input.keyPressed(KeyCode.KEY_P)) {
            renderer.nodeDebug = !renderer.nodeDebug;
        }

        if (mode == Mode.PLAY) {
            updateMovement();
        }

        return true;
    }

    private static void updateMovement() {
        if (moveCooldown > 0) {
            moveCooldown--;
            return;
        }

        //double movePerTick = Player.MAX_SPEED / FRAMERATE;

        Player player = level.getPlayer();
        Position newPos = player.getPosition();
        boolean moved = false;
        if (input.keyDown(KeyCode.KEY_A) && player.getX() > 0) {
            Position testPos = newPos.copy().offset(-1, 0);
            if (!level.blocks(testPos.toTilePosition(), player)) {
                newPos = testPos;
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_D) && player.getX() < level.width - 1) {
            Position testPos = newPos.copy().offset(1, 0);
            if (!level.blocks(testPos.toTilePosition(), player)) {
                newPos = testPos;
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_W) && player.getY() > 0) {
            Position testPos = newPos.copy().offset(0, -1);
            if (!level.blocks(testPos.toTilePosition(), player)) {
                newPos = testPos;
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_S) && player.getY() < level.height - 1) {
           Position testPos = newPos.copy().offset(0, 1);
            if (!level.blocks(testPos.toTilePosition(), player)) {
                newPos = testPos;
                moved = true;
            }
        }

        if (moved && !level.blocks(newPos.toTilePosition(), player)) {
            player.move(newPos);
            moveCooldown = 5;
        }
    }

}
