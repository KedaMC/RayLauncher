package net.crescent.module;

import net.crescent.module.hud.CpsModule;
import net.crescent.module.hud.FpsModule;
import net.crescent.module.hud.KeystrokesModule;
import net.crescent.module.hud.PingModule;

import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = List.of(
            new FpsModule(),
            new CpsModule(),
            new PingModule(),
            new KeystrokesModule()
    );

    private ModuleManager() {
    }

    public static List<Module> getModules() {
        return MODULES;
    }
}
