package com.movtery.zalithlauncher.game.control.zl1;

/**
 * Launcher actions Zalith Launcher 1 special buttons can trigger.
 * Implemented by the game screen.
 */
public interface Zl1ControlActions {
    /** Special "Keyboard" button. */
    void onSwitchKeyboard();

    /** Special "Mouse" (virtual mouse) button. */
    void onToggleMouse();

    /** Special "Menu" button. */
    void onOpenMenu();
}
