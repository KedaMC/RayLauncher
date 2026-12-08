package net.crescent.module.hud;

import net.crescent.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingModule extends Module {
    public PingModule() {
        super("Ping", true);
    }

    @Override
    public int render(DrawContext ctx, MinecraftClient mc, int x, int y) {
        String text = "- ms";
        if (mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                text = entry.getLatency() + " ms";
            }
        }
        ctx.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFF);
        return 10;
    }
}
