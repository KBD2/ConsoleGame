package net.kbd2.consolegame.input;

import net.kbd2.consolegame.util.WinApi;

import java.util.HashMap;
import java.util.Map;

public class InputHandler {
    private final Map<KeyCode, Boolean> pressedPrevTick;
    private final Map<KeyCode, Boolean> pressedThisTick;

    public InputHandler() {
        this.pressedPrevTick = new HashMap<>();
        this.pressedThisTick = new HashMap<>();
    }

    public void tick() {
        this.pressedPrevTick.clear();
        this.pressedPrevTick.putAll(this.pressedThisTick);
        for (KeyCode key : KeyCode.values()) {
            this.pressedThisTick.put(key, WinApi.getAsyncKeyState(key.code) < 0);
        }
    }

    public boolean keyDown(KeyCode key) {
        return this.pressedThisTick.get(key);
    }

    public boolean keyPressed(KeyCode key) {
        return this.pressedThisTick.get(key) && !this.pressedPrevTick.get(key);
    }
}
