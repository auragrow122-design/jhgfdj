package dev.asxar.module;

import dev.asxar.module.impl.combat.KillAura;
import dev.asxar.module.impl.combat.TriggerBot;
import dev.asxar.module.impl.misc.Optimization;
import dev.asxar.module.impl.render.ESP;
import dev.asxar.module.impl.render.Visuals;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        register(new KillAura());
        register(new TriggerBot());
        register(new ESP());
        register(new Visuals());
        register(new Optimization());
    }

    private static void register(Module m) { MODULES.add(m); }

    public static List<Module> getAll() { return MODULES; }

    public static List<Module> byCategory(Category c) {
        return MODULES.stream().filter(m -> m.getCategory() == c).toList();
    }

    public static Module byName(String name) {
        return MODULES.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public static void tickAll() {
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onTick();
        }
    }

    public static void panic() {
        // Admin kill-switch: hamma modulni o'chiradi va keyingi tickda qayta yoqilmaydi
        for (Module m : MODULES) m.setEnabled(false);
    }
}