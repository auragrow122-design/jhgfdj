package dev.asxar.module;

public enum Category {
    COMBAT("Combat"),
    RENDER("Render"),
    VISUALS("Visuals"),
    MISC("Misc");

    public final String label;
    Category(String label) { this.label = label; }
}