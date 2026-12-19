package com.movtery.zalithlauncher.game.control.zl1;

import androidx.annotation.Keep;

import java.util.HashMap;
import java.util.Map;

/**
 * Button data of a Zalith Launcher 1 layout (ported from net.kdt.pojavlaunch.customcontrols.ControlData).
 * Field names are part of the layout file format and must not change.
 */
@Keep
public class Zl1ControlData {
    public static final int SPECIALBTN_KEYBOARD = -1;
    public static final int SPECIALBTN_TOGGLECTRL = -2;
    public static final int SPECIALBTN_MOUSEPRI = -3;
    public static final int SPECIALBTN_MOUSESEC = -4;
    public static final int SPECIALBTN_VIRTUALMOUSE = -5;
    public static final int SPECIALBTN_MOUSEMID = -6;
    public static final int SPECIALBTN_SCROLLUP = -7;
    public static final int SPECIALBTN_SCROLLDOWN = -8;
    public static final int SPECIALBTN_MENU = -9;

    // Internal usage only
    public transient boolean isHideable;

    /**
     * Dynamic position expressions, evaluated against the screen so a layout adapts to other devices.
     */
    public String dynamicX, dynamicY;
    public boolean isToggle, passThruEnabled;
    public String name;
    public int[] keycodes;      //Should store up to 4 keys
    public float opacity;       //Alpha value from 0 to 1;
    public int bgColor;
    public int strokeColor;
    public float strokeWidth;     // Dp instead of % now
    public float cornerRadius;  //0-100%
    public boolean isSwipeable;
    public boolean displayInGame;
    public boolean displayInMenu;

    private float width;         //Dp instead of Px now
    private float height;        //Dp instead of Px now

    public Zl1ControlData() {
        this("New", new int[]{});
    }

    public Zl1ControlData(String name, int[] keycodes) {
        this(name, keycodes,
                Float.toString(Zl1Environment.screenWidth() / 2f),
                Float.toString(Zl1Environment.screenHeight() / 2f),
                50, 50, false);
    }

    public Zl1ControlData(String name, int[] keycodes, String dynamicX, String dynamicY, float width, float height, boolean isToggle) {
        this(name, keycodes, dynamicX, dynamicY, width, height, isToggle, 1, 0x4D000000, 0xFFFFFFFF, 0, 0, true, true, false, false);
    }

    public Zl1ControlData(String name, int[] keycodes, String dynamicX, String dynamicY, float width, float height, boolean isToggle, float opacity, int bgColor, int strokeColor, float strokeWidth, float cornerRadius, boolean displayInGame, boolean displayInMenu, boolean isSwipable, boolean mousePassthrough) {
        this.name = name;
        this.keycodes = inflateKeycodeArray(keycodes);
        this.dynamicX = dynamicX;
        this.dynamicY = dynamicY;
        this.width = width;
        this.height = height;
        this.isToggle = isToggle;
        this.opacity = opacity;
        this.bgColor = bgColor;
        this.strokeColor = strokeColor;
        this.strokeWidth = strokeWidth;
        this.cornerRadius = cornerRadius;
        this.displayInGame = displayInGame;
        this.displayInMenu = displayInMenu;
        this.isSwipeable = isSwipable;
        this.passThruEnabled = mousePassthrough;
    }

    //Deep copy constructor
    public Zl1ControlData(Zl1ControlData data) {
        this(data.name, data.keycodes, data.dynamicX, data.dynamicY, data.width, data.height,
                data.isToggle, data.opacity, data.bgColor, data.strokeColor, data.strokeWidth,
                data.cornerRadius, data.displayInGame, data.displayInMenu, data.isSwipeable, data.passThruEnabled);
    }

    private static int[] inflateKeycodeArray(int[] keycodes) {
        int[] inflatedArray = new int[]{0, 0, 0, 0};
        if (keycodes != null) {
            System.arraycopy(keycodes, 0, inflatedArray, 0, Math.min(keycodes.length, inflatedArray.length));
        }
        return inflatedArray;
    }

    /**
     * Makes the data safe to use after it was read from a (possibly hand-edited) file.
     */
    public void sanitize() {
        if (name == null) name = "";
        keycodes = inflateKeycodeArray(keycodes);
        if (!Zl1Environment.isValidString(dynamicX)) dynamicX = "0";
        if (!Zl1Environment.isValidString(dynamicY)) dynamicY = "0";
        if (Float.isNaN(opacity) || Float.isInfinite(opacity)) opacity = 1f;
        if (width <= 0f || Float.isNaN(width) || Float.isInfinite(width)) width = 50f;
        if (height <= 0f || Float.isNaN(height) || Float.isInfinite(height)) height = 50f;
    }

    public float insertDynamicPos(String dynamicPos) {
        if (dynamicPos == null) return 0f;
        // Insert value to ${variable}
        String insertedPos = insertValues(dynamicPos, fillConversionMap());
        // Calculate, because the dynamic position contains some math equations
        return Zl1Expression.evaluate(insertedPos);
    }

    private static String insertValues(String value, Map<String, String> keyValueMap) {
        String result = value;
        for (Map.Entry<String, String> entry : keyValueMap.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    public boolean containsKeycode(int keycodeToCheck) {
        for (int keycode : keycodes)
            if (keycodeToCheck == keycode)
                return true;
        return false;
    }

    //Getters || setters (with conversion for ease of use)
    public float getWidth() {
        return Zl1Environment.dpToPx(width);
    }

    public void setWidth(float widthInPx) {
        width = Zl1Environment.pxToDp(widthInPx);
    }

    public float getHeight() {
        return Zl1Environment.dpToPx(height);
    }

    public void setHeight(float heightInPx) {
        height = Zl1Environment.pxToDp(heightInPx);
    }

    /**
     * Values the dynamic position expressions can refer to.
     */
    private Map<String, String> fillConversionMap() {
        Map<String, String> valueMap = new HashMap<>(12);
        int screenWidth = Zl1Environment.screenWidth();
        int screenHeight = Zl1Environment.screenHeight();
        valueMap.put("top", "0");
        valueMap.put("left", "0");
        valueMap.put("margin", Integer.toString((int) Zl1ControlInterface.getMarginDistance()));
        valueMap.put("right", Float.toString(screenWidth - getWidth()));
        valueMap.put("bottom", Float.toString(screenHeight - getHeight()));
        valueMap.put("width", Float.toString(getWidth()));
        valueMap.put("height", Float.toString(getHeight()));
        valueMap.put("screen_width", Integer.toString(screenWidth));
        valueMap.put("screen_height", Integer.toString(screenHeight));
        valueMap.put("preferred_scale", Float.toString(Zl1Environment.BUTTON_SCALE));
        return valueMap;
    }
}
