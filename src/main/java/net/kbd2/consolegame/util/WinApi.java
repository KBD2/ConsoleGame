package net.kbd2.consolegame.util;

import com.sun.jna.Function;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import net.kbd2.consolegame.ConsoleGame;

// https://stackoverflow.com/questions/52767585/how-can-you-use-vt100-escape-codes-in-java-on-windows#comment92458018_52767586 was helpful
public class WinApi {
    private static final Function getAsyncKeyStateFunc = Function.getFunction("user32", "GetAsyncKeyState");
    public static Short getAsyncKeyState(int key) {
        return (Short) getAsyncKeyStateFunc.invoke(Short.class, new Object[]{key});
    }

    private static final Function setConsoleOutputCPFunc = Function.getFunction("kernel32", "SetConsoleOutputCP");
    public static Boolean setConsoleOutputCP(int codePage) {
        return (Boolean) setConsoleOutputCPFunc.invoke(Boolean.class, new Object[]{codePage});
    }

    private static final Function getStdHandleFunc = Function.getFunction("kernel32", "GetStdHandle");
    public static WinNT.HANDLE getStdHandle(int device) {
        return (WinNT.HANDLE) getStdHandleFunc.invoke(WinNT.HANDLE.class, new Object[]{device});
    }

    private static final Function getFocusFunc = Function.getFunction("user32", "GetFocus");
    public static WinNT.HWND getFocus() {
        return (WinNT.HWND) getFocusFunc.invoke(WinNT.HWND.class, new Object[]{});
    }

    private static final Function getActiveWindowFunc = Function.getFunction("user32", "GetActiveWindow");
    public static WinNT.HWND getActiveWindow() {
        return (WinNT.HWND) getActiveWindowFunc.invoke(WinDef.HWND.class, new Object[]{});
    }

    private static final Function getForegroundWindowFunc = Function.getFunction("user32", "GetForegroundWindow");
    public static WinNT.HWND getForegroundWindow() {
        return (WinNT.HWND) getForegroundWindowFunc.invoke(WinDef.HWND.class, new Object[]{});
    }

    private static final Function getWindowThreadProcessIdFunc = Function.getFunction("user32", "GetWindowThreadProcessId");
    public static Long getWindowThreadProcessId(WinDef.HWND handle) {
        return (Long) getWindowThreadProcessIdFunc.invoke(Long.class, new Object[]{handle});
    }

    private static final Function findWindowWFunc = Function.getFunction("user32", "FindWindowW");
    public static WinDef.HWND findWindowW(String title) {
        return (WinDef.HWND) findWindowWFunc.invoke(WinDef.HWND.class, new Object[]{null, new WString(title)});
    }

    public static boolean isTerminalFocused() {
        WinDef.HWND foreground = WinApi.getForegroundWindow();
        return foreground != null && foreground.getPointer().equals(WinApi.findWindowW(ConsoleGame.TITLE).getPointer());
    }
}
