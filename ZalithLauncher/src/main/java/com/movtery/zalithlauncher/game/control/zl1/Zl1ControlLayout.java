package com.movtery.zalithlauncher.game.control.zl1;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Runtime host of a Zalith Launcher 1 layout
 * (ported from net.kdt.pojavlaunch.customcontrols.ControlLayout, without the editor parts).
 * <p>
 * Touches that land on empty space are not consumed, so they reach whatever is below this view.
 */
@SuppressLint("ViewConstructor")
public class Zl1ControlLayout extends FrameLayout {
    private Zl1CustomControls mLayout;
    private List<Zl1ControlInterface> mButtons;
    private boolean mControlVisible = true;
    private boolean mGrabbing = false;
    private Zl1ControlActions mActions;

    /* Pass through: view receiving the synthesized touches */
    private View mPassThroughTarget;
    private View mPassThroughOwner;
    private long mPassThroughDownTime;

    private final HashMap<View, Zl1ControlInterface> mapTable = new HashMap<>();

    public Zl1ControlLayout(Context ctx) {
        super(ctx);
        Zl1Environment.init(ctx);
        setClipChildren(false);
    }

    public void setActions(Zl1ControlActions actions) {
        this.mActions = actions;
    }

    public void setPassThroughTarget(View target) {
        this.mPassThroughTarget = target;
    }

    public void loadLayout(Zl1CustomControls controlLayout) {
        removeAllButtons();
        mapTable.clear();
        mLayout = null;
        mButtons = null;
        if (controlLayout == null) return;

        controlLayout.sanitize();
        mLayout = controlLayout;

        // Joystick(s) first, to workaround the touch dispatch
        for (Zl1JoystickData joystick : mLayout.mJoystickDataList) {
            addJoystickView(joystick);
        }

        for (Zl1ControlData button : mLayout.mControlDataList) {
            addControlView(button);
        }

        for (Zl1DrawerData drawerData : mLayout.mDrawerDataList) {
            addDrawerView(drawerData);
        }

        mLayout.scaledAt = Zl1Environment.BUTTON_SCALE;

        mButtons = null;
        getButtonChildren();
        applyVisibility();
    }

    private void prepare(View view, Zl1ControlInterface button) {
        view.setAlpha(button.getProperties().opacity);
        view.setFocusable(false);
        view.setFocusableInTouchMode(false);
    }

    private void addControlView(Zl1ControlData data) {
        Zl1ControlButton view = new Zl1ControlButton(this, data);
        prepare(view, view);
        addView(view);
    }

    private void addDrawerView(Zl1DrawerData drawerData) {
        Zl1ControlDrawer view = new Zl1ControlDrawer(this, drawerData);
        prepare(view, view);
        addView(view);
        for (Zl1ControlData subButton : drawerData.buttonProperties) {
            Zl1ControlSubButton sub = new Zl1ControlSubButton(this, subButton, view);
            prepare(sub, sub);
            addView(sub);
            view.addButton(sub);
        }
    }

    private void addJoystickView(Zl1JoystickData data) {
        Zl1ControlJoystick view = new Zl1ControlJoystick(this, data);
        prepare(view, view);
        addView(view);
    }

    private void removeAllButtons() {
        for (Zl1ControlInterface button : getButtonChildren()) {
            removeView(button.getControlView());
        }
        mButtons = null;
    }

    public float getLayoutScale() {
        return mLayout == null ? Zl1Environment.BUTTON_SCALE : mLayout.scaledAt;
    }

    public boolean areControlVisible() {
        return mControlVisible;
    }

    public void toggleControlVisible() {
        setControlVisible(!mControlVisible);
    }

    public void setControlVisible(boolean isVisible) {
        mControlVisible = isVisible;
        applyVisibility();
    }

    public void setGrabbing(boolean grabbing) {
        if (mGrabbing == grabbing) return;
        mGrabbing = grabbing;
        applyVisibility();
    }

    private void applyVisibility() {
        for (Zl1ControlInterface button : getButtonChildren()) {
            Zl1ControlData p = button.getProperties();
            button.setVisible(((p.displayInGame && mGrabbing) || (p.displayInMenu && !mGrabbing)) && mControlVisible);
        }
    }

    private List<Zl1ControlInterface> getButtonChildren() {
        if (mButtons == null) {
            mButtons = new ArrayList<>();
            for (int i = 0; i < getChildCount(); ++i) {
                View v = getChildAt(i);
                if (v instanceof Zl1ControlInterface) mButtons.add((Zl1ControlInterface) v);
            }
        }
        return mButtons;
    }

    /** Release every pressed key (used when the layout gets hidden or the game menu opens). */
    public void releaseAll() {
        for (Zl1ControlInterface button : getButtonChildren()) {
            View v = button.getControlView();
            if (v.isPressed() || v.isActivated()) {
                long now = SystemClock.uptimeMillis();
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0, 0, 0);
                v.dispatchTouchEvent(cancel);
                cancel.recycle();
            }
        }
        mapTable.clear();
        endPassThrough();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;
        Zl1Environment.setScreenSize(w, h);
        refreshControlButtonPositions();
    }

    public void refreshControlButtonPositions() {
        for (Zl1ControlInterface button : getButtonChildren()) {
            button.setDynamicX(button.getProperties().dynamicX);
            button.setDynamicY(button.getProperties().dynamicY);
        }
    }

    /* Swipe handling, only to be called from a button */
    public void onTouch(View v, MotionEvent ev) {
        Zl1ControlInterface lastControlButton = mapTable.get(v);

        // Map location to screen coordinates
        ev.offsetLocation(v.getX(), v.getY());

        if (ev.getActionMasked() == MotionEvent.ACTION_UP
                || ev.getActionMasked() == MotionEvent.ACTION_CANCEL
                || ev.getActionMasked() == MotionEvent.ACTION_POINTER_UP) {
            if (lastControlButton != null) lastControlButton.sendKeyPresses(false);
            mapTable.put(v, null);
            return;
        }

        if (ev.getActionMasked() != MotionEvent.ACTION_MOVE) return;

        if (lastControlButton != null) {
            View last = lastControlButton.getControlView();
            if (ev.getX() > last.getX() && ev.getX() < last.getX() + last.getWidth()
                    && ev.getY() > last.getY() && ev.getY() < last.getY() + last.getHeight()) {
                return;
            }
        }

        if (lastControlButton != null) lastControlButton.sendKeyPresses(false);
        mapTable.remove(v);

        for (Zl1ControlInterface button : getButtonChildren()) {
            if (!button.getProperties().isSwipeable) continue;
            View bv = button.getControlView();
            if (ev.getX() > bv.getX() && ev.getX() < bv.getX() + bv.getWidth()
                    && ev.getY() > bv.getY() && ev.getY() < bv.getY() + bv.getHeight()) {
                if (!button.equals(lastControlButton)) {
                    button.sendKeyPresses(true);
                    mapTable.put(v, button);
                    return;
                }
            }
        }
    }

    /* Pass through: forward the finger of a button to the view below as a regular single touch */
    public void passThroughMove(View owner, MotionEvent event) {
        if (mPassThroughTarget == null) return;
        if (mPassThroughOwner != null && mPassThroughOwner != owner) return;

        float x = event.getX() + owner.getX();
        float y = event.getY() + owner.getY();
        if (mPassThroughOwner == null) {
            mPassThroughOwner = owner;
            mPassThroughDownTime = SystemClock.uptimeMillis();
            dispatchPassThrough(MotionEvent.ACTION_DOWN, x, y, event.getPointerId(0));
        }
        dispatchPassThrough(MotionEvent.ACTION_MOVE, x, y, event.getPointerId(0));
    }

    public void passThroughEnd(View owner, MotionEvent event) {
        if (mPassThroughOwner != owner) return;
        float x = event.getX() + owner.getX();
        float y = event.getY() + owner.getY();
        dispatchPassThrough(MotionEvent.ACTION_CANCEL, x, y, event.getPointerId(0));
        mPassThroughOwner = null;
    }

    private void endPassThrough() {
        if (mPassThroughOwner != null) {
            dispatchPassThrough(MotionEvent.ACTION_CANCEL, 0, 0, 0);
            mPassThroughOwner = null;
        }
    }

    private void dispatchPassThrough(int action, float x, float y, int pointerId) {
        if (mPassThroughTarget == null) return;
        MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[1];
        props[0] = new MotionEvent.PointerProperties();
        props[0].id = pointerId;
        props[0].toolType = MotionEvent.TOOL_TYPE_FINGER;
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[1];
        coords[0] = new MotionEvent.PointerCoords();
        coords[0].x = x;
        coords[0].y = y;
        coords[0].pressure = 1f;
        coords[0].size = 1f;
        MotionEvent ev = MotionEvent.obtain(mPassThroughDownTime, SystemClock.uptimeMillis(),
                action, 1, props, coords, 0, 0, 1f, 1f, 0, 0, 0, 0);
        mPassThroughTarget.dispatchTouchEvent(ev);
        ev.recycle();
    }

    public void notifySwitchKeyboard() {
        if (mActions != null) mActions.onSwitchKeyboard();
    }

    public void notifyToggleMouse() {
        if (mActions != null) mActions.onToggleMouse();
    }

    public void notifyAppMenu() {
        if (mActions != null) mActions.onOpenMenu();
    }
}
