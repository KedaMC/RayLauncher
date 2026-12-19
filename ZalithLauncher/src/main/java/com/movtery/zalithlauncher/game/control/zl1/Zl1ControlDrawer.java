package com.movtery.zalithlauncher.game.control.zl1;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

/**
 * A Zalith Launcher 1 drawer: a button that expands/collapses a group of sub buttons
 * (ported from net.kdt.pojavlaunch.customcontrols.buttons.ControlDrawer, runtime part only).
 */
@SuppressLint("ViewConstructor")
public class Zl1ControlDrawer extends Zl1ControlButton {
    public final ArrayList<Zl1ControlSubButton> buttons;
    public final Zl1DrawerData drawerData;
    public final Zl1ControlLayout parentLayout;
    public boolean areButtonsVisible;

    public Zl1ControlDrawer(Zl1ControlLayout layout, Zl1DrawerData drawerData) {
        super(layout, drawerData.properties);
        buttons = new ArrayList<>(drawerData.buttonProperties.size());
        this.parentLayout = layout;
        this.drawerData = drawerData;
        areButtonsVisible = false;
    }

    public void addButton(Zl1ControlData properties) {
        addButton(new Zl1ControlSubButton(parentLayout, properties, this));
    }

    public void addButton(Zl1ControlSubButton button) {
        buttons.add(button);
        syncButtons();
        setControlButtonVisibility(button, areButtonsVisible);
    }

    private void setControlButtonVisibility(Zl1ControlButton button, boolean isVisible) {
        button.getControlView().setVisibility(isVisible ? VISIBLE : GONE);
    }

    private void switchButtonVisibility() {
        areButtonsVisible = !areButtonsVisible;
        int visibility = areButtonsVisible ? VISIBLE : GONE;
        for (Zl1ControlButton button : buttons) {
            button.getControlView().setVisibility(visibility);
        }
    }

    //Syncing stuff
    private void alignButtons() {
        if (buttons == null) return;
        if (drawerData.orientation == Zl1DrawerData.Orientation.FREE) return;

        int margin = (int) Zl1ControlInterface.getMarginDistance();

        for (int i = 0; i < buttons.size(); ++i) {
            switch (drawerData.orientation) {
                case RIGHT:
                    buttons.get(i).setDynamicX(generateDynamicX(getX() + (drawerData.properties.getWidth() + margin) * (i + 1)));
                    buttons.get(i).setDynamicY(generateDynamicY(getY()));
                    break;

                case LEFT:
                    buttons.get(i).setDynamicX(generateDynamicX(getX() - (drawerData.properties.getWidth() + margin) * (i + 1)));
                    buttons.get(i).setDynamicY(generateDynamicY(getY()));
                    break;

                case UP:
                    buttons.get(i).setDynamicY(generateDynamicY(getY() - (drawerData.properties.getHeight() + margin) * (i + 1)));
                    buttons.get(i).setDynamicX(generateDynamicX(getX()));
                    break;

                case DOWN:
                    buttons.get(i).setDynamicY(generateDynamicY(getY() + (drawerData.properties.getHeight() + margin) * (i + 1)));
                    buttons.get(i).setDynamicX(generateDynamicX(getX()));
                    break;
            }
            buttons.get(i).updateProperties();
        }
    }

    private void resizeButtons() {
        if (buttons == null || drawerData.orientation == Zl1DrawerData.Orientation.FREE) return;
        for (Zl1ControlSubButton subButton : buttons) {
            subButton.mProperties.setWidth(mProperties.getWidth());
            subButton.mProperties.setHeight(mProperties.getHeight());
            subButton.updateProperties();
        }
    }

    public void syncButtons() {
        alignButtons();
        resizeButtons();
    }

    @Override
    public Zl1ControlData preProcessProperties(Zl1ControlData properties, Zl1ControlLayout layout) {
        Zl1ControlData data = super.preProcessProperties(properties, layout);
        data.isHideable = true;
        return data;
    }

    @Override
    public void setVisible(boolean isVisible) {
        int visibility = isVisible ? VISIBLE : GONE;
        setVisibility(visibility);

        if (visibility == GONE || areButtonsVisible) {
            for (Zl1ControlSubButton button : buttons) {
                button.getControlView().setVisibility(isVisible ? VISIBLE : (!mProperties.isHideable && getVisibility() == GONE) ? VISIBLE : View.GONE);
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_UP: // 1
            case MotionEvent.ACTION_POINTER_UP: // 6
                switchButtonVisibility();
                break;
        }
        return true;
    }

    @Override
    public void setX(float x) {
        super.setX(x);
        alignButtons();
    }

    @Override
    public void setY(float y) {
        super.setY(y);
        alignButtons();
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        super.setLayoutParams(params);
        syncButtons();
    }

    public Zl1DrawerData getDrawerData() {
        return drawerData;
    }
}
