package com.movtery.zalithlauncher.game.control.zl1;

import androidx.annotation.Keep;

/** Joystick data of a Zalith Launcher 1 layout. Field names are part of the file format. */
@Keep
public class Zl1JoystickData extends Zl1ControlData {
    /* Whether the joystick can stay forward */
    public boolean forwardLock = false;
    /*
     * Whether the finger tracking is absolute (joystick jumps to where you touched)
     * or relative (joystick stays in the center)
     */
    public boolean absolute = false;

    public Zl1JoystickData() {
        super();
    }
}
