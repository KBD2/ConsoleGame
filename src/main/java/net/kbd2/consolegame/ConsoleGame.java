package net.kbd2.consolegame;

import net.kbd2.consolegame.gfx.Renderer;
import net.kbd2.consolegame.gfx.TerminalOutput;
import net.kbd2.consolegame.input.InputHandler;
import net.kbd2.consolegame.input.KeyCode;
import net.kbd2.consolegame.level.Level;
import net.kbd2.consolegame.level.entity.Player;
import net.kbd2.consolegame.level.generation.LevelGenerator;
import net.kbd2.consolegame.util.Position;
import net.kbd2.consolegame.util.WinApi;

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

    private static LevelGenerator generator;

    private static final AtomicBoolean flag = new AtomicBoolean(false);

    private static int moveCooldown;

    private static boolean genDebug = false;

    public static void debug(String message) {
        System.out.println(message);
    }

    static void main() throws InterruptedException {
        renderer = new Renderer();

        generator = new LevelGenerator(2);
        generator.generate();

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
                (long) (1_000_000.0/30.0),
                TimeUnit.MICROSECONDS
        );

        while (true) {
            Thread.sleep(0, 1_000);
            if (flag.get()) {
                flag.set(false);
                if (genDebug) {
                    renderer.renderQuadTree(generator.getTree());
                } else {
                    renderer.render(level);
                }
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

    private static boolean update() {
        input.tick();

        if (moveCooldown > 0) {
            moveCooldown--;
            return true;
        }

        if (!WinApi.isTerminalFocused()) {
            return true;
        }

        if (input.keyDown(KeyCode.KEY_ESC)) {
            return false;
        }

        Player player = level.getPlayer();
        Position newPos = player.getPosition();
        boolean moved = false;
        if (input.keyDown(KeyCode.KEY_A) && player.getX() > 0) {
            Position testPos = newPos.copy().sub(1, 0);
            if (!level.blocks(testPos)) {
                newPos.sub(1, 0);
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_D) && player.getX() < level.width - 1) {
            Position testPos = newPos.copy().add(1, 0);
            if (!level.blocks(testPos)) {
                newPos.add(1, 0);
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_W) && player.getY() > 0) {
            Position testPos = newPos.copy().sub(0, 1);
            if (!level.blocks(testPos)) {
                newPos.sub(0, 1);
                moved = true;
            }
        }
        if (input.keyDown(KeyCode.KEY_S) && player.getY() < level.height - 1) {
            Position testPos = newPos.copy().add(0, 1);
            if (!level.blocks(testPos)) {
                newPos.add(0, 1);
                moved = true;
            }
        }

        if (input.keyPressed(KeyCode.KEY_G)) {
            generator.generate();
            genDebug = true;
        }

        if (moved && !level.blocks(newPos)) {
            player.move(newPos);
            moveCooldown = 0;//3;
        }
        return true;
    }

}
