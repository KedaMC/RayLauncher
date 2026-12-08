package net.crescent.module.hud;

import net.crescent.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

/**
 * W / A / S / D on the top row, then Space, LMB and RMB across the bottom.
 * Each key lights up while held. Keys are labelled with whatever the player has bound.
 */
public class KeystrokesModule extends Module {
    private static final int SIZE = 22;
    private static final int GAP = 2;

    public KeystrokesModule() {
        super("Keystrokes", true);
    }

    @Override
    public int render(DrawContext ctx, MinecraftClient mc, int x, int y) {
        GameOptions o = mc.options;

        // Top row: W above A S D
        drawKey(ctx, mc, label(o.forwardKey), o.forwardKey.isPressed(), x + SIZE + GAP, y);
        drawKey(ctx, mc, label(o.leftKey), o.leftKey.isPressed(), x, y + SIZE + GAP);
        drawKey(ctx, mc, label(o.backKey), o.backKey.isPressed(), x + SIZE + GAP, y + SIZE + GAP);
        drawKey(ctx, mc, label(o.rightKey), o.rightKey.isPressed(), x + 2 * (SIZE + GAP), y + SIZE + GAP);

        // Bottom row: LMB, RMB, Space spanning the width
        int row3 = y + 2 * (SIZE + GAP);
        drawKey(ctx, mc, "LMB", o.attackKey.isPressed(), x, row3);
        drawKey(ctx, mc, "RMB", o.useKey.isPressed(), x + SIZE + GAP, row3);
        drawKey(ctx, mc, "Space", o.jumpKey.isPressed(), x + 2 * (SIZE + GAP), row3);

        return 3 * (SIZE + GAP);
    }

    private static String label(KeyBinding key) {
        return key.getBoundKeyLocalizedText().getString().toUpperCase();
    }

    private static void drawKey(DrawContext ctx, MinecraftClient mc, String label, boolean pressed, int x, int y) {
        int bg = pressed ? 0xAAFFFFFF : 0x80000000;
        int fg = pressed ? 0xFF000000 : 0xFFFFFFFF;
        ctx.fill(x, y, x + SIZE, y + SIZE, bg);
        int textWidth = mc.textRenderer.getWidth(label);
        ctx.drawText(mc.textRenderer, label, x + (SIZE - textWidth) / 2, y + (SIZE - 8) / 2, fg, false);
    }
}
