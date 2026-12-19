package com.movtery.zalithlauncher.game.control.zl1;

import androidx.annotation.Keep;

import java.util.ArrayList;

/** Drawer data of a Zalith Launcher 1 layout. Field names are part of the file format. */
@Keep
public class Zl1DrawerData {
    public final ArrayList<Zl1ControlData> buttonProperties;
    public final Zl1ControlData properties;
    public Orientation orientation;

    @Keep
    public enum Orientation {
        DOWN,
        LEFT,
        UP,
        RIGHT,
        FREE
    }

    public Zl1DrawerData() {
        this(new ArrayList<>(), new Zl1ControlData("Drawer", new int[]{}), Orientation.LEFT);
    }

    public Zl1DrawerData(ArrayList<Zl1ControlData> buttonProperties, Zl1ControlData properties, Orientation orientation) {
        this.buttonProperties = buttonProperties;
        this.properties = properties;
        this.orientation = orientation;
    }

    /** Makes the data safe to use after it was read from a (possibly hand-edited) file. */
    public void sanitize() {
        properties.sanitize();
        for (Zl1ControlData data : buttonProperties) data.sanitize();
        if (orientation == null) orientation = Orientation.LEFT;
    }
}
