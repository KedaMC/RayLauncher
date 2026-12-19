package com.movtery.zalithlauncher.game.control.zl1;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Reads Zalith Launcher 1 layout files, upgrading older layout versions in memory
 * (ported from net.kdt.pojavlaunch.customcontrols.LayoutConverter; nothing is written back).
 */
public final class Zl1LayoutLoader {
    private static final Gson GSON = new Gson();
    /** Newest layout version Zalith Launcher 1 writes. */
    public static final int LATEST_VERSION = 8;

    private Zl1LayoutLoader() {}

    /** @throws IOException if the layout version is not supported */
    public static Zl1CustomControls parse(String jsonString) throws IOException, JSONException {
        JSONObject root = new JSONObject(jsonString);
        Zl1CustomControls layout;
        if (!root.has("version")) { //v1 layout
            layout = convertV1Layout(root);
        } else {
            int version = root.getInt("version");
            if (version == 2) {
                layout = convertV2Layout(root);
            } else if (version == 3 || version == 4 || version == 5) {
                layout = convertV3_4Layout(root);
            } else if (version == 6 || version == 7) {
                layout = convertV6_7Layout(root);
            } else if (version == 8) {
                layout = GSON.fromJson(jsonString, Zl1CustomControls.class);
            } else {
                throw new IOException("Unsupported Zalith Launcher 1 layout version: " + version);
            }
        }
        if (layout == null) throw new IOException("Empty layout");
        layout.sanitize();
        return layout;
    }

    /**
     * Normalize the layout to v8 from v6/7. An issue from the joystick height and position has to be fixed.
     */
    private static Zl1CustomControls convertV6_7Layout(JSONObject oldLayoutJson) {
        Zl1CustomControls layout = GSON.fromJson(oldLayoutJson.toString(), Zl1CustomControls.class);
        if (layout.mJoystickDataList != null) {
            for (Zl1JoystickData data : layout.mJoystickDataList) {
                if (data == null || data.dynamicX == null || data.dynamicY == null) continue;
                if (data.getHeight() > data.getWidth()) {
                    // Make the size square, adjust the dynamic position related to height
                    float ratio = data.getHeight() / data.getWidth();
                    data.dynamicX = data.dynamicX.replace("${height}", "(" + ratio + " * ${height})");
                    data.dynamicY = data.dynamicY.replace("${height}", "(" + ratio + " * ${height})") + " + (" + (ratio - 1) + " * ${height})";
                    data.setHeight(data.getWidth());
                }
            }
        }
        layout.version = 8;
        return layout;
    }

    /**
     * Normalize the layout to v6 from v3/4: The stroke width is no longer dependant on the button size
     */
    private static Zl1CustomControls convertV3_4Layout(JSONObject oldLayoutJson) {
        Zl1CustomControls layout = GSON.fromJson(oldLayoutJson.toString(), Zl1CustomControls.class);
        layout.sanitize();
        convertStrokeWidth(layout);
        layout.version = 6;
        return layout;
    }

    private static Zl1CustomControls convertV2Layout(JSONObject oldLayoutJson) throws JSONException {
        Zl1CustomControls layout = GSON.fromJson(oldLayoutJson.toString(), Zl1CustomControls.class);
        JSONArray layoutMainArray = oldLayoutJson.getJSONArray("mControlDataList");
        layout.mControlDataList = new ArrayList<>(layoutMainArray.length());
        for (int i = 0; i < layoutMainArray.length(); i++) {
            JSONObject button = layoutMainArray.getJSONObject(i);
            Zl1ControlData n_button = GSON.fromJson(button.toString(), Zl1ControlData.class);
            fillOldPosition(n_button, button);
            layout.mControlDataList.add(n_button);
        }
        JSONArray layoutDrawerArray = oldLayoutJson.getJSONArray("mDrawerDataList");
        layout.mDrawerDataList = new ArrayList<>();
        for (int i = 0; i < layoutDrawerArray.length(); i++) {
            JSONObject button = layoutDrawerArray.getJSONObject(i);
            JSONObject buttonProperties = button.getJSONObject("properties");
            Zl1DrawerData n_button = GSON.fromJson(button.toString(), Zl1DrawerData.class);
            fillOldPosition(n_button.properties, buttonProperties);
            layout.mDrawerDataList.add(n_button);
        }
        layout.sanitize();
        convertStrokeWidth(layout);

        layout.version = 3;
        return layout;
    }

    private static void fillOldPosition(Zl1ControlData data, JSONObject json) throws JSONException {
        if (!Zl1Environment.isValidString(data.dynamicX) && json.has("x")) {
            double ratio = json.getDouble("x") / Zl1Environment.screenWidth();
            data.dynamicX = ratio + " * ${screen_width}";
        }
        if (!Zl1Environment.isValidString(data.dynamicY) && json.has("y")) {
            double ratio = json.getDouble("y") / Zl1Environment.screenHeight();
            data.dynamicY = ratio + " * ${screen_height}";
        }
    }

    private static Zl1CustomControls convertV1Layout(JSONObject oldLayoutJson) throws JSONException {
        Zl1CustomControls empty = new Zl1CustomControls();
        JSONArray layoutMainArray = oldLayoutJson.getJSONArray("mControlDataList");
        for (int i = 0; i < layoutMainArray.length(); i++) {
            JSONObject button = layoutMainArray.getJSONObject(i);
            Zl1ControlData n_button = new Zl1ControlData();
            int[] keycodes = new int[]{0, 0, 0, 0};
            n_button.dynamicX = button.optString("dynamicX", "");
            n_button.dynamicY = button.optString("dynamicY", "");
            fillOldPosition(n_button, button);
            n_button.name = button.getString("name");
            n_button.opacity = ((float) ((button.getInt("transparency") - 100) * -1)) / 100f;
            n_button.passThruEnabled = button.getBoolean("passThruEnabled");
            n_button.isToggle = button.getBoolean("isToggle");
            n_button.setHeight(button.getInt("height"));
            n_button.setWidth(button.getInt("width"));
            n_button.bgColor = 0x4d000000;
            n_button.strokeWidth = 0;
            if (button.getBoolean("isRound")) {
                n_button.cornerRadius = 35f;
            }
            int next_idx = 0;
            if (button.getBoolean("holdShift")) {
                keycodes[next_idx] = 340; //GLFW_KEY_LEFT_SHIFT
                next_idx++;
            }
            if (button.getBoolean("holdCtrl")) {
                keycodes[next_idx] = 341; //GLFW_KEY_LEFT_CONTROL
                next_idx++;
            }
            if (button.getBoolean("holdAlt")) {
                keycodes[next_idx] = 342; //GLFW_KEY_LEFT_ALT
                next_idx++;
            }
            keycodes[next_idx] = button.getInt("keycode");
            n_button.keycodes = keycodes;
            empty.mControlDataList.add(n_button);
        }
        empty.scaledAt = (float) oldLayoutJson.getDouble("scaledAt");
        empty.version = 3;
        return empty;
    }

    /**
     * Convert the layout stroke width to the V5 form
     */
    private static void convertStrokeWidth(Zl1CustomControls layout) {
        for (Zl1ControlData data : layout.mControlDataList) {
            data.strokeWidth = Zl1Environment.pxToDp(computeStrokeWidth(data.strokeWidth, data.getWidth(), data.getHeight()));
        }

        for (Zl1DrawerData data : layout.mDrawerDataList) {
            data.properties.strokeWidth = Zl1Environment.pxToDp(computeStrokeWidth(data.properties.strokeWidth, data.properties.getWidth(), data.properties.getHeight()));
            for (Zl1ControlData subButtonData : data.buttonProperties) {
                subButtonData.strokeWidth = Zl1Environment.pxToDp(computeStrokeWidth(subButtonData.strokeWidth, data.properties.getWidth(), data.properties.getWidth()));
            }
        }
    }

    /**
     * Convert a size percentage into a px size, used by older layout versions
     */
    private static int computeStrokeWidth(float widthInPercent, float width, float height) {
        float maxSize = Math.max(width, height);
        return (int) ((maxSize / 2) * (widthInPercent / 100));
    }
}
