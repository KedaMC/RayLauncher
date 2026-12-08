package net.crescent.module.hud;

import net.crescent.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsModule extends Module {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    public CpsModule() {
        super("CPS", true);
    }

    /** Called from MouseMixin on every button press. 0 = left, 1 = right. */
    public static synchronized void registerClick(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) LEFT.addLast(now);
        else if (button == 1) RIGHT.addLast(now);
    }

    private static int countWithinSecond(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
            clicks.pollFirst();
        }
        return clicks.size();
    }

    @Override
    public synchronized int render(DrawContext ctx, MinecraftClient mc, int x, int y) {
        long now = System.currentTimeMillis();
        String text = countWithinSecond(LEFT, now) + " | " + countWithinSecond(RIGHT, now) + " CPS";
        ctx.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFF);
        return 10;
    }
}
