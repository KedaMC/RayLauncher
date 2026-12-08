package net.crescent.module.hud;

import net.crescent.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsModule extends Module {
    public FpsModule() {
        super("FPS", true);
    }

    @Override
    public int render(DrawContext ctx, MinecraftClient mc, int x, int y) {
        ctx.drawTextWithShadow(mc.textRenderer, mc.getCurrentFps() + " FPS", x, y, 0xFFFFFF);
        return 10;
    }
}
