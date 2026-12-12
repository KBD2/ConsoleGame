package net.kbd2.consolegame.input;

import net.kbd2.consolegame.util.WinApi;

public class InputHandler {
    public InputHandler() {
    }

    public boolean keyDown(KeyCode key) {
        return WinApi.getAsyncKeyState(key.code) < 0;
    }
}
