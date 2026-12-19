package com.movtery.zalithlauncher.game.control.zl1;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.CallSuper;

/**
 * Behavior shared by every Zalith Launcher 1 control view
 * (ported from net.kdt.pojavlaunch.customcontrols.buttons.ControlInterface, runtime part only).
 * Sending keys has to be implemented by sub classes.
 */
public interface Zl1ControlInterface {
    View getControlView();

    Zl1ControlData getProperties();

    default void setProperties(Zl1ControlData properties) {
        setProperties(properties, true);
    }

    default void setVisible(boolean isVisible) {
        if (getProperties().isHideable)
            getControlView().setVisibility(isVisible ? VISIBLE : GONE);
    }

    void sendKeyPresses(boolean isDown);

    default void onGrabState(boolean isGrabbing) {
        Zl1ControlLayout parent = getControlLayoutParent();
        if (parent == null) return;
        setVisible(((getProperties().displayInGame && isGrabbing) || (getProperties().displayInMenu && !isGrabbing)) && parent.areControlVisible());
    }

    default Zl1ControlLayout getControlLayoutParent() {
        View parent = (View) getControlView().getParent();
        //Drawer sub buttons live inside the layout directly, same as buttons
        return parent instanceof Zl1ControlLayout ? (Zl1ControlLayout) parent : null;
    }

    /**
     * Apply conversion steps for when the view is created
     */
    default Zl1ControlData preProcessProperties(Zl1ControlData properties, Zl1ControlLayout layout) {
        //Size
        properties.setWidth(properties.getWidth() / layout.getLayoutScale() * Zl1Environment.BUTTON_SCALE);
        properties.setHeight(properties.getHeight() / layout.getLayoutScale() * Zl1Environment.BUTTON_SCALE);
        //Visibility
        properties.isHideable = !properties.containsKeycode(Zl1ControlData.SPECIALBTN_TOGGLECTRL) && !properties.containsKeycode(Zl1ControlData.SPECIALBTN_VIRTUALMOUSE);
        return properties;
    }

    default void updateProperties() {
        setProperties(getProperties());
    }

    /* This function should be overridden to store the properties */
    @CallSuper
    default void setProperties(Zl1ControlData properties, boolean changePos) {
        if (changePos) {
            getControlView().setX(properties.insertDynamicPos(getProperties().dynamicX));
            getControlView().setY(properties.insertDynamicPos(getProperties().dynamicY));
        }

        // Recycle layout params
        ViewGroup.LayoutParams params = getControlView().getLayoutParams();
        if (params == null)
            params = new FrameLayout.LayoutParams((int) properties.getWidth(), (int) properties.getHeight());
        params.width = (int) properties.getWidth();
        params.height = (int) properties.getHeight();
        getControlView().setLayoutParams(params);
    }

    /**
     * Apply the background according to properties
     */
    default void setBackground() {
        GradientDrawable gd = getControlView().getBackground() instanceof GradientDrawable
                ? (GradientDrawable) getControlView().getBackground()
                : new GradientDrawable();
        Zl1ControlLayout parent = getControlLayoutParent();
        float scale = parent == null ? 1f : parent.getLayoutScale() / 100f;
        gd.setColor(getProperties().bgColor);
        gd.setStroke((int) Zl1Environment.dpToPx(getProperties().strokeWidth * scale), getProperties().strokeColor);
        gd.setCornerRadius(computeCornerRadius(getProperties().cornerRadius));

        getControlView().setBackground(gd);
    }

    /**
     * Apply the dynamic equation on the x axis.
     */
    default void setDynamicX(String dynamicX) {
        getProperties().dynamicX = dynamicX;
        getControlView().setX(getProperties().insertDynamicPos(dynamicX));
    }

    /**
     * Apply the dynamic equation on the y axis.
     */
    default void setDynamicY(String dynamicY) {
        getProperties().dynamicY = dynamicY;
        getControlView().setY(getProperties().insertDynamicPos(dynamicY));
    }

    /**
     * Generate a dynamic equation from an absolute position, used to scale properly across devices
     */
    default String generateDynamicX(float x) {
        int screenWidth = Zl1Environment.screenWidth();
        if (x + (getProperties().getWidth() / 2f) > screenWidth / 2f) {
            return (x + getProperties().getWidth()) / screenWidth + " * ${screen_width} - ${width}";
        } else {
            return x / screenWidth + " * ${screen_width}";
        }
    }

    /**
     * Generate a dynamic equation from an absolute position, used to scale properly across devices
     */
    default String generateDynamicY(float y) {
        int screenHeight = Zl1Environment.screenHeight();
        if (y + (getProperties().getHeight() / 2f) > screenHeight / 2f) {
            return (y + getProperties().getHeight()) / screenHeight + " * ${screen_height} - ${height}";
        } else {
            return y / screenHeight + " * ${screen_height}";
        }
    }

    /**
     * Convert a corner radius percentage into a px corner radius
     */
    default float computeCornerRadius(float radiusInPercent) {
        float minSize = Math.min(getProperties().getWidth(), getProperties().getHeight());
        return (minSize / 2) * (radiusInPercent / 100);
    }

    /**
     * Wrapper for multiple injections at once
     */
    default void injectBehaviors() {
        injectProperties();
        injectTouchEventBehavior();
        injectLayoutParamBehavior();
    }

    default void injectProperties() {
        getControlView().post(() -> getControlView().setTranslationZ(10));
    }

    /**
     * Inject a touch listener on the view that always consumes its touches
     */
    default void injectTouchEventBehavior() {
        getControlView().setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                view.onTouchEvent(event);
                return true;
            }
        });
    }

    default void injectLayoutParamBehavior() {
        getControlView().addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            getProperties().setWidth(right - left);
            getProperties().setHeight(bottom - top);
            setBackground();

            // Re-calculate position
            getControlView().setX(getControlView().getX());
            getControlView().setY(getControlView().getY());
        });
    }

    static float getMarginDistance() {
        return Zl1Environment.dpToPx(2);
    }
}
