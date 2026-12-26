package dev.asxar.module.impl.misc;

import dev.asxar.module.Category;
import dev.asxar.module.Module;

public class Optimization extends Module {
    private static volatile Optimization instance;

    private boolean entityCulling = true;
    private double cullDistance = 48.0;
    private boolean fastParticles = true;
    private boolean disableFog = true;

    public Optimization() {
        super("Optimization", "Entity culling, FPS boost, tuman o'chirish.", Category.MISC);
        instance = this;
    }

    public static Optimization get() { return instance; }

    public boolean isEntityCulling() { return isEnabled() && entityCulling; }
    public double getCullDistance() { return cullDistance; }
    public boolean isFastParticles() { return isEnabled() && fastParticles; }
    public boolean isDisableFog() { return isEnabled() && disableFog; }

    public void setCullDistance(double d) { this.cullDistance = d; }
}