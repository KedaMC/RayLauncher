package com.movtery.zalithlauncher.game.control.zl1;

import android.annotation.SuppressLint;
import android.view.ViewGroup;

/**
 * A button that belongs to a drawer
 * (ported from net.kdt.pojavlaunch.customcontrols.buttons.ControlSubButton, runtime part only).
 */
@SuppressLint("ViewConstructor")
public class Zl1ControlSubButton extends Zl1ControlButton {
    public final Zl1ControlDrawer parentDrawer;

    public Zl1ControlSubButton(Zl1ControlLayout layout, Zl1ControlData properties, Zl1ControlDrawer parentDrawer) {
        super(layout, properties);
        this.parentDrawer = parentDrawer;

        filterProperties();
    }

    private void filterProperties() {
        if (parentDrawer != null && parentDrawer.drawerData.orientation != Zl1DrawerData.Orientation.FREE) {
            mProperties.setHeight(parentDrawer.getProperties().getHeight());
            mProperties.setWidth(parentDrawer.getProperties().getWidth());
        }
        setProperties(mProperties, false);
    }

    @Override
    public void setVisible(boolean isVisible) {
        // STUB, visibility handled by the ControlDrawer
    }

    @Override
    public void onGrabState(boolean isGrabbing) {
        // STUB, visibility lifecycle handled by the ControlDrawer
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        if (parentDrawer != null && parentDrawer.drawerData.orientation != Zl1DrawerData.Orientation.FREE) {
            params.width = (int) parentDrawer.mProperties.getWidth();
            params.height = (int) parentDrawer.mProperties.getHeight();
        }
        super.setLayoutParams(params);
    }
}
