package com.movtery.zalithlauncher.game.control.zl1;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import com.movtery.inputmap.keycodes.LwjglGlfwKeycode;

import org.lwjgl.glfw.CallbackBridge;

/**
 * A regular Zalith Launcher 1 button
 * (ported from net.kdt.pojavlaunch.customcontrols.buttons.ControlButton, runtime part only).
 */
@SuppressLint({"ViewConstructor", "AppCompatCustomView"})
public class Zl1ControlButton extends TextView implements Zl1ControlInterface {
    private final Paint mRectPaint = new Paint();
    protected Zl1ControlData mProperties;
    private final Zl1ControlLayout mControlLayout;

    /* Cache value from the ControlData radius for drawing purposes */
    private float mComputedRadius;

    protected boolean mIsToggled = false;
    protected boolean mIsPointerOutOfBounds = false;

    public Zl1ControlButton(Zl1ControlLayout layout, Zl1ControlData properties) {
        super(layout.getContext());
        mControlLayout = layout;

        setGravity(Gravity.CENTER);
        setAllCaps(Zl1Environment.BUTTON_ALL_CAPS);
        setTextColor(Color.WHITE);
        setPadding(4, 4, 4, 4);
        setTextSize(14); // Nullify the default size setting
        setOutlineProvider(null); // Disable shadow casting, removing one drawing pass

        //When a button is created, the width/height has yet to be processed to fit the scaling.
        setProperties(preProcessProperties(properties, layout));

        injectBehaviors();
    }

    @Override
    public View getControlView() {
        return this;
    }

    @Override
    public Zl1ControlData getProperties() {
        return mProperties;
    }

    @Override
    public void setProperties(Zl1ControlData properties, boolean changePos) {
        mProperties = properties;
        Zl1ControlInterface.super.setProperties(properties, changePos);
        mComputedRadius = Zl1ControlInterface.super.computeCornerRadius(mProperties.cornerRadius);

        if (mProperties.isToggle) {
            //For the toggle layer
            final TypedValue value = new TypedValue();
            Context context = getContext();
            if (context.getTheme().resolveAttribute(android.R.attr.colorAccent, value, true)) {
                mRectPaint.setColor(value.data);
            } else {
                mRectPaint.setColor(0xFF7C4DFF);
            }
            mRectPaint.setAlpha(128);
        } else {
            mRectPaint.setColor(Color.WHITE);
            mRectPaint.setAlpha(60);
        }

        setText(properties.name);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mIsToggled || (!mProperties.isToggle && isActivated()))
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), mComputedRadius, mComputedRadius, mRectPaint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                //Send the event to be taken as a mouse action
                if (getProperties().passThruEnabled && CallbackBridge.isGrabbing()) {
                    mControlLayout.passThroughMove(this, event);
                }

                //If out of bounds
                if (event.getX() < getControlView().getLeft() || event.getX() > getControlView().getRight() ||
                        event.getY() < getControlView().getTop() || event.getY() > getControlView().getBottom()) {
                    if (getProperties().isSwipeable && !mIsPointerOutOfBounds) {
                        //Remove keys
                        if (!triggerToggle()) {
                            sendKeyPresses(false);
                        }
                    }
                    mIsPointerOutOfBounds = true;
                    mControlLayout.onTouch(this, event);
                    break;
                }

                //Else if we now are in bounds
                if (mIsPointerOutOfBounds) {
                    mControlLayout.onTouch(this, event);
                    //RE-press the button
                    if (getProperties().isSwipeable && !getProperties().isToggle) {
                        sendKeyPresses(true);
                    }
                }
                mIsPointerOutOfBounds = false;
                break;

            case MotionEvent.ACTION_DOWN: // 0
            case MotionEvent.ACTION_POINTER_DOWN: // 5
                if (!getProperties().isToggle) {
                    sendKeyPresses(true);
                }
                break;

            case MotionEvent.ACTION_UP: // 1
            case MotionEvent.ACTION_CANCEL: // 3
            case MotionEvent.ACTION_POINTER_UP: // 6
                if (getProperties().passThruEnabled) {
                    mControlLayout.passThroughEnd(this, event);
                }
                if (mIsPointerOutOfBounds) mControlLayout.onTouch(this, event);
                mIsPointerOutOfBounds = false;

                if (!triggerToggle()) {
                    sendKeyPresses(false);
                }
                break;

            default:
                return false;
        }

        return super.onTouchEvent(event);
    }

    /** @return true if the toggle system is triggered */
    public boolean triggerToggle() {
        if (mProperties.isToggle) {
            mIsToggled = !mIsToggled;
            invalidate();
            sendKeyPresses(mIsToggled);
            return true;
        }
        return false;
    }

    @Override
    public void sendKeyPresses(boolean isDown) {
        setActivated(isDown);
        for (int keycode : mProperties.keycodes) {
            if (keycode > 0) {
                CallbackBridge.sendKeyPress(keycode, CallbackBridge.getCurrentMods(), isDown);
                CallbackBridge.setModifiers(keycode, isDown);
            } else if (keycode < 0) {
                sendSpecialKey(keycode, isDown);
            }
            //keycode 0 is an unused slot
        }
    }

    private void sendSpecialKey(int keycode, boolean isDown) {
        switch (keycode) {
            case Zl1ControlData.SPECIALBTN_KEYBOARD:
                if (isDown) mControlLayout.notifySwitchKeyboard();
                break;

            case Zl1ControlData.SPECIALBTN_TOGGLECTRL:
                if (isDown) mControlLayout.toggleControlVisible();
                break;

            case Zl1ControlData.SPECIALBTN_VIRTUALMOUSE:
                if (isDown) mControlLayout.notifyToggleMouse();
                break;

            case Zl1ControlData.SPECIALBTN_MOUSEPRI:
                CallbackBridge.sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_LEFT, isDown);
                break;

            case Zl1ControlData.SPECIALBTN_MOUSEMID:
                CallbackBridge.sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_MIDDLE, isDown);
                break;

            case Zl1ControlData.SPECIALBTN_MOUSESEC:
                CallbackBridge.sendMouseButton(LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_RIGHT, isDown);
                break;

            case Zl1ControlData.SPECIALBTN_SCROLLDOWN:
                if (!isDown) CallbackBridge.sendScroll(0, 1d);
                break;

            case Zl1ControlData.SPECIALBTN_SCROLLUP:
                if (!isDown) CallbackBridge.sendScroll(0, -1d);
                break;

            case Zl1ControlData.SPECIALBTN_MENU:
                mControlLayout.notifyAppMenu();
                break;
        }
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }
}
