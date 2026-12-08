package net.crescent.gui;

import net.crescent.module.Module;
import net.crescent.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Toggle menu for HUD modules. Opened with Right Shift by default. */
public class ModMenuScreen extends Screen {
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING = 24;

    public ModMenuScreen() {
        super(Text.literal("Crescent"));
    }

    @Override
    protected void init() {
        int y = 40;
        for (Module module : ModuleManager.getModules()) {
            ButtonWidget button = ButtonWidget.builder(label(module), b -> {
                module.toggle();
                b.setMessage(label(module));
            }).dimensions(width / 2 - BUTTON_WIDTH / 2, y, BUTTON_WIDTH, BUTTON_HEIGHT).build();
            addDrawableChild(button);
            y += SPACING;
        }
    }

    private static Text label(Module module) {
        return Text.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
