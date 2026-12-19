package com.movtery.zalithlauncher.game.control.zl1;

import androidx.annotation.Keep;

import java.util.ArrayList;
import java.util.List;

/** A whole Zalith Launcher 1 layout. Field names are part of the file format. */
@Keep
public class Zl1CustomControls {
    public int version = 7;
    public float scaledAt = 100f;
    public List<Zl1ControlData> mControlDataList = new ArrayList<>();
    public List<Zl1DrawerData> mDrawerDataList = new ArrayList<>();
    public List<Zl1JoystickData> mJoystickDataList = new ArrayList<>();
    public Zl1InfoData mControlInfoDataList = new Zl1InfoData();

    public Zl1CustomControls() {
    }

    /** Replaces missing parts and invalid values (hand-edited or damaged files) with safe ones. */
    public void sanitize() {
        if (mControlDataList == null) mControlDataList = new ArrayList<>();
        if (mDrawerDataList == null) mDrawerDataList = new ArrayList<>();
        if (mJoystickDataList == null) mJoystickDataList = new ArrayList<>();
        if (mControlInfoDataList == null) mControlInfoDataList = new Zl1InfoData();
        if (scaledAt <= 0f || Float.isNaN(scaledAt) || Float.isInfinite(scaledAt)) scaledAt = 100f;
        mControlDataList.removeIf(d -> d == null);
        mDrawerDataList.removeIf(d -> d == null || d.properties == null || d.buttonProperties == null);
        mJoystickDataList.removeIf(d -> d == null);
        for (Zl1ControlData data : mControlDataList) data.sanitize();
        for (Zl1DrawerData data : mDrawerDataList) data.sanitize();
        for (Zl1JoystickData data : mJoystickDataList) data.sanitize();
    }
}
