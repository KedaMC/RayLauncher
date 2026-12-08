package net.crescent.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * A HUD module. Subclasses draw themselves at (x, y) and return the height they used,
 * so the HUD renderer can stack modules without hard-coded offsets.
 */
public abstract class Module {
    private final String name;
    private boolean enabled;

    protected Module(String name, boolean enabledByDefault) {
        this.name = name;
        this.enabled = enabledByDefault;
    }

    public String getName() {
        return name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        enabled = !enabled;
    }

    /** Draws the module at (x, y). Returns the vertical space used in pixels. */
    public abstract int render(DrawContext ctx, MinecraftClient mc, int x, int y);
}
