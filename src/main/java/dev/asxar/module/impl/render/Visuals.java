package dev.asxar.module.impl.render;

import dev.asxar.module.Category;
import dev.asxar.module.Module;

public class Visuals extends Module {
    private static float skyR = 0.05f, skyG = 0.02f, skyB = 0.12f;
    private boolean customSky = true;
    private boolean hudWatermark = true;

    public Visuals() {
        super("Visuals", "Osmon rangi, HUD va vizual effektlar.", Category.VISUALS);
    }

    public boolean isCustomSky() { return isEnabled() && customSky; }
    public float getSkyR() { return skyR; }
    public float getSkyG() { return skyG; }
    public float getSkyB() { return skyB; }

    public void setSky(float r, float g, float b) {
        skyR = r; skyG = g; skyB = b;
    }

    public boolean isHudWatermark() { return isEnabled() && hudWatermark; }
}